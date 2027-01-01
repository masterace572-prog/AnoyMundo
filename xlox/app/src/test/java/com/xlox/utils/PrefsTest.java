package com.xlox.utils;

import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class PrefsTest {
    @Test
    public void wrongTypedBooleanFallsBackInsteadOfCrashing() {
        Context context = RuntimeEnvironment.getApplication();
        context.getSharedPreferences("settings", Context.MODE_PRIVATE).edit()
                .putString("fixture_boolean", "not-a-boolean").commit();
        Prefs prefs = new Prefs(context);
        assertTrue(prefs.getBool("fixture_boolean", true));
        assertFalse(prefs.getBool("fixture_boolean", false));
    }
}
