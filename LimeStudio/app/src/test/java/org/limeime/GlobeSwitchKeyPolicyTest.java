package org.limeime;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GlobeSwitchKeyPolicyTest {

    @Test
    public void multipleActivatedIms_alwaysCyclesLimeIm() {
        assertFalse(LIMEService.shouldFallbackToSystemImeOnGlobeTap(2, false));
        assertFalse(LIMEService.shouldFallbackToSystemImeOnGlobeTap(3, true));
    }

    @Test
    public void singleActivatedIm_inEnglishMode_returnsToLimeIm() {
        assertFalse(LIMEService.shouldFallbackToSystemImeOnGlobeTap(1, true));
    }

    @Test
    public void singleOrZeroActivatedIm_inChineseMode_fallsBackToSystemIme() {
        assertTrue(LIMEService.shouldFallbackToSystemImeOnGlobeTap(1, false));
        assertTrue(LIMEService.shouldFallbackToSystemImeOnGlobeTap(0, false));
    }
}
