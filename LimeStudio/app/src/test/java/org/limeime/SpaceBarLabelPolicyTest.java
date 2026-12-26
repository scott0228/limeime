package org.limeime;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class SpaceBarLabelPolicyTest {

    @Test
    public void customImUsesDatabaseFullName() {
        assertEquals("嘸蝦米", LIMEKeyboardSwitcher.resolveSpaceBarLabel(
                false, LIMEKeyboardSwitcher.MODE_TEXT, true, "custom", "自建", "嘸蝦米"));
    }

    @Test
    public void customImFallsBackToShortNameWhenFullNameBlank() {
        assertEquals("自建", LIMEKeyboardSwitcher.resolveSpaceBarLabel(
                false, LIMEKeyboardSwitcher.MODE_TEXT, true, "custom", "自建", "  "));
    }

    @Test
    public void builtinChineseImUsesShortName() {
        assertEquals("注音", LIMEKeyboardSwitcher.resolveSpaceBarLabel(
                false, LIMEKeyboardSwitcher.MODE_TEXT, true, "phonetic", "注音", "注音輸入法"));
        assertEquals("倉頡", LIMEKeyboardSwitcher.resolveSpaceBarLabel(
                false, LIMEKeyboardSwitcher.MODE_TEXT, true, "cj", "倉頡", "倉頡輸入法"));
    }

    @Test
    public void englishModeShowsEn() {
        assertEquals("EN", LIMEKeyboardSwitcher.resolveSpaceBarLabel(
                false, LIMEKeyboardSwitcher.MODE_TEXT, false, "custom", "自建", "嘸蝦米"));
        assertEquals("EN", LIMEKeyboardSwitcher.resolveSpaceBarLabel(
                false, LIMEKeyboardSwitcher.MODE_URL, false, "custom", "自建", "嘸蝦米"));
    }

    @Test
    public void symbolsAndPhoneModesKeepIcon() {
        assertNull(LIMEKeyboardSwitcher.resolveSpaceBarLabel(
                true, LIMEKeyboardSwitcher.MODE_TEXT, true, "custom", "自建", "嘸蝦米"));
        assertNull(LIMEKeyboardSwitcher.resolveSpaceBarLabel(
                false, LIMEKeyboardSwitcher.MODE_PHONE, false, "custom", "自建", "嘸蝦米"));
    }
}
