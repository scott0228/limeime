package org.limeime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.limeime.candidate.CandidateView;
import org.limeime.keyboard.LIMEKeyboardBaseView;

public class EInkModePolicyTest {

    @Test
    public void candidateScroll_eInkMode_jumpsDirectlyToTargetInOneStep() {
        assertEquals(640, CandidateView.nextScrollXForStep(0, 640, true));
        assertEquals(0, CandidateView.nextScrollXForStep(640, 0, true));
    }

    @Test
    public void candidateScroll_normalMode_stepsIncrementally() {
        assertEquals(20, CandidateView.nextScrollXForStep(0, 640, false));
        assertEquals(620, CandidateView.nextScrollXForStep(640, 0, false));
        assertEquals(15, CandidateView.nextScrollXForStep(0, 15, false));
    }

    @Test
    public void keyInvalidation_eInkMode_skipsTransientNormalKeyFlashes() {
        assertTrue(LIMEKeyboardBaseView.shouldSkipKeyInvalidationInEInkMode(true, false, false));
        assertFalse(LIMEKeyboardBaseView.shouldSkipKeyInvalidationInEInkMode(true, true, false));
        assertFalse(LIMEKeyboardBaseView.shouldSkipKeyInvalidationInEInkMode(true, false, true));
        assertFalse(LIMEKeyboardBaseView.shouldSkipKeyInvalidationInEInkMode(false, false, false));
    }

    @Test
    public void eInkEmojiPanelColors_isOpaqueWhiteBackgroundWithBlackForeground() {
        LIMEService.EmojiPanelColors colors = LIMEService.eInkEmojiPanelColors();
        assertEquals(0xFFFFFFFF, colors.searchBackground);
        assertEquals(0xFF000000, colors.searchText);
        assertEquals(0xFF000000, colors.iconText);
    }
}
