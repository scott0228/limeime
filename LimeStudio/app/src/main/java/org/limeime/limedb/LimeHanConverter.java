/*
 *
 *  *
 *  **    Copyright 2026, The LimeIME Open Source Project
 *  **
 *  **    Project Url: http://github.com/lime-ime/limeime/
 *  **
 *  **    This program is free software: you can redistribute it and/or modify
 *  **    it under the terms of the GNU General Public License as published by
 *  **    the Free Software Foundation, either version 3 of the License, or
 *  **    (at your option) any later version.
 *  *
 *  **    This program is distributed in the hope that it will be useful,
 *  **    but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  **    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  **    GNU General Public License for more details.
 *  *
 *  **    You should have received a copy of the GNU General Public License
 *  **    along with this program.  If not, see <http://www.gnu.org/licenses/>.
 *  *
 *
 */


package org.limeime.limedb;



import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import org.limeime.global.BoundedLruCache;


/**
 * Helper for Han character conversion and base-frequency lookup.
 *
 * <p>This class wraps a lightweight read-only SQLite database ("hanconvertv2.db")
 * that provides mappings and base frequency scores used when loading mapping
 * tables and computing default base scores for characters/phrases.
 *
 * <p>Primary responsibilities:
 * <ul>
 *   <li>Lookup of base frequency scores via {@link #getBaseScore(String)}</li>
 *   <li>Conversion between Traditional and Simplified Chinese via {@link #convert(String, Integer)}</li>
 * </ul>
 *
 * @author Art Hung
 */
public class LimeHanConverter extends SQLiteOpenHelper {

	private final static boolean DEBUG = false;
	private final static String TAG = "LimeHanConverter";
	
	
	private final static String DATABASE_NAME = "hanconvertv2.db";
	private final static int DATABASE_VERSION = 59;


	private static final String FIELD_CODE = "code";
	private static final String FIELD_WORD = "word";
	private static final String FIELD_SCORE = "score";

	// Small bounded cache (~16 KB) avoids per-character SQLite queries during TC<->SC conversion.
	private final BoundedLruCache<Integer, String> convertCache = new BoundedLruCache<>(256);

	
	public LimeHanConverter(Context context) {
		super(context != null && context.getApplicationContext() != null
				? context.getApplicationContext() : context,
				DATABASE_NAME, null, DATABASE_VERSION);
	}
	/**
	 * Count total amount of specific table


	public int countMapping(String table) {
		if(DEBUG)
			Log.i(TAG,"countMapping() on table:" + table);

		try {
			SQLiteDatabase db = this.getReadableDatabase();
			
			Cursor cursor = db.rawQuery("SELECT * FROM " + table, null);
			if(cursor ==null) return 0; 
			int total = cursor.getCount();
			cursor.close();
			if(DEBUG)
					Log.i(TAG, "countMapping" + "Table," + table + ": " + total);
			return total;
		} catch (Exception e) {
			Log.e(TAG, "Error in Han conversion", e);
		}
		return 0;
	}
	/**
	 * Create SQLite Database and create related tables
	 */
	@Override
	public void onCreate(SQLiteDatabase db) {
		// ignore error when create tables
	}

	/**
	 * Upgrade current database
	 */
	@Override
	public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

		
	}

	@Override
	public void onOpen(SQLiteDatabase db) {
		super.onOpen(db);
		LimeDatabaseFile.applyMemoryPragmas(db, -256);
	}

	@Override
	public synchronized void close() {
		convertCache.clear();
		super.close();
	}
	
	public int getBaseScore(String input) {
        if (DEBUG)
            Log.i(TAG, "getBaseScore()");
        int score = 0;
        if (input != null && !input.isEmpty()) {
            Cursor cursor = null;

            try {
                SQLiteDatabase db = this.getReadableDatabase();

                // Use parameterized query to prevent SQL injection
                cursor = db.query("TCSC", new String[]{FIELD_SCORE}, FIELD_CODE + " = ?"
                        , new String[]{input}, null, null, null, null);
                if (cursor != null && cursor.moveToFirst()) {
                    score = cursor.getInt(0);
                } else if (input.length() > 1)
                    score = 1;  //phase has default score = 1

            } catch (Exception e) {
                Log.e(TAG, "Error in Han conversion", e);
            } finally {
                // Ensure cursor is closed even if exception occurs
                if (cursor != null) {
                    cursor.close();
                }
            }
        }
        return score;
    }
	
	public String convert(String input, Integer hanConvertOption){
		if (input == null || input.isEmpty() || hanConvertOption == null || hanConvertOption == 0) {
			return input != null ? input : "";
		}
		final String tablename;
		if (hanConvertOption == 1) { //TC to SC
			tablename = "TCSC";
		} else if (hanConvertOption == 2) { // SC to TC
			tablename = "SCTC";
		} else {
			return input;
		}
		StringBuilder output = new StringBuilder(input.length());
		Cursor cursor = null;
		SQLiteDatabase db = null;
		final String[] selectionArgs = new String[1];
		final String[] projection = new String[]{FIELD_WORD};
		try {
			for (int i = 0; i < input.length(); i++) {
				char ch = input.charAt(i);
				int cacheKey = (hanConvertOption << 16) | ch;
				String cached = convertCache.get(cacheKey);
				if (cached != null) {
					output.append(cached);
					continue;
				}
				if (db == null) {
					db = this.getReadableDatabase();
				}
				selectionArgs[0] = String.valueOf(ch);
				cursor = db.query(tablename, projection, FIELD_CODE + " = ?",
						selectionArgs, null, null, null, null);
				String mapped;
				if (cursor != null && cursor.moveToFirst()) {
					String word = cursor.getString(0);
					mapped = (word != null) ? word : selectionArgs[0];
				} else {
					mapped = selectionArgs[0];
				}
				convertCache.put(cacheKey, mapped);
				output.append(mapped);
				if (cursor != null) {
					cursor.close();
					cursor = null;
				}
			}
		} catch (Exception e) {
			Log.e(TAG, "Error in Han conversion", e);
			return input;	// never lose a part of the text
		} finally {
			// Ensure cursor is closed even if exception occurs
			if (cursor != null) {
				cursor.close();
			}
		}
		return output.toString();
	}
}
