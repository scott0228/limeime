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

package org.limeime.global;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.ToIntFunction;

/**
 * Thread-safe bounded LRU cache with optional item-weight accounting.
 *
 * <p>Uses pure JDK collections (no Android framework dependencies) so it works identically
 * on device and in JVM unit tests without mocking.
 */
public class BoundedLruCache<K, V> {

    private final LinkedHashMap<K, V> map;
    private final int maxSize;
    private final ToIntFunction<V> weightFn;
    private int currentSize;

    public BoundedLruCache(int maxSize) {
        this(maxSize, null);
    }

    public BoundedLruCache(int maxSize, ToIntFunction<V> weightFn) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("maxSize must be > 0");
        }
        this.maxSize = maxSize;
        this.weightFn = weightFn;
        this.map = new LinkedHashMap<>(Math.min(maxSize, 64), 0.75f, true);
    }

    private int weightOf(V value) {
        if (value == null) return 0;
        if (weightFn == null) return 1;
        return Math.max(1, weightFn.applyAsInt(value));
    }

    public synchronized V get(K key) {
        if (key == null) return null;
        return map.get(key);
    }

    public synchronized V put(K key, V value) {
        if (key == null || value == null) return null;
        V previous = map.put(key, value);
        if (previous != null) {
            currentSize -= weightOf(previous);
        }
        currentSize += weightOf(value);
        trimToSizeLocked(maxSize);
        return previous;
    }

    public synchronized V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        if (key == null) return null;
        V oldValue = map.get(key);
        V newValue = remappingFunction.apply(key, oldValue);
        if (newValue == null) {
            if (oldValue != null) {
                map.remove(key);
                currentSize -= weightOf(oldValue);
            }
            return null;
        }
        map.put(key, newValue);
        if (oldValue != null) {
            currentSize -= weightOf(oldValue);
        }
        currentSize += weightOf(newValue);
        trimToSizeLocked(maxSize);
        return newValue;
    }

    public synchronized V remove(K key) {
        if (key == null) return null;
        V previous = map.remove(key);
        if (previous != null) {
            currentSize -= weightOf(previous);
        }
        return previous;
    }

    public synchronized void clear() {
        map.clear();
        currentSize = 0;
    }

    public synchronized void trimToSize(int targetMaxSize) {
        trimToSizeLocked(Math.max(0, targetMaxSize));
    }

    public synchronized int size() {
        return map.size();
    }

    public synchronized int totalWeight() {
        return currentSize;
    }

    public synchronized List<K> keySnapshot() {
        return new ArrayList<>(map.keySet());
    }

    private void trimToSizeLocked(int limit) {
        if (limit <= 0) {
            map.clear();
            currentSize = 0;
            return;
        }
        Iterator<Map.Entry<K, V>> it = map.entrySet().iterator();
        while (currentSize > limit && it.hasNext()) {
            Map.Entry<K, V> eldest = it.next();
            it.remove();
            currentSize -= weightOf(eldest.getValue());
        }
        if (map.isEmpty()) {
            currentSize = 0;
        }
    }
}
