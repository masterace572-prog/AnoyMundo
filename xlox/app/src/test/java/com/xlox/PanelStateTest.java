package com.xlox;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class PanelStateTest {
    @Test public void safetyUsesExactPanelWords() {
        assertEquals(R.color.home_safe, PanelState.homeColour(" Safe "));
        assertEquals(R.color.home_unsafe, PanelState.homeColour("UNSAFE"));
        assertEquals(R.color.home_unsafe, PanelState.homeColour("Not safe"));
        assertEquals(R.color.text_secondary, PanelState.homeColour("safe?"));
        assertEquals(R.color.text_secondary, PanelState.homeColour("unknown"));
        assertEquals(R.color.text_secondary, PanelState.homeColour(null));
    }

    @Test public void reportsOnlyObservedResults() {
        assertEquals(R.string.panel_no_check, PanelState.label(true, false, false, -1, 10, 60));
        assertEquals(R.string.panel_no_check, PanelState.label(true, false, false, 12, 10, 60));
        assertEquals(R.string.panel_recent, PanelState.label(true, false, false, 2, 61, 60));
        assertEquals(R.string.panel_old_check, PanelState.label(true, false, false, 2, 62, 60));
        assertEquals(R.string.panel_offline, PanelState.label(false, false, false, 2, 10, 60));
        assertEquals(R.string.panel_verifying, PanelState.label(true, true, true, 2, 10, 60));
        assertEquals(R.string.panel_unknown, PanelState.label(true, false, true, 2, 10, 60));
    }
}
