package com.xlox.utils;

import android.app.Application;
import android.content.Context;
import android.provider.Settings;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.File;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Host-side rules for the in-container game Android ID: format, persistence,
 * the pending/applied restart semantics the Device sheet displays, and the
 * fail-safe "original passthrough" default.
 */
@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 28)
public class DeviceIdentityTest {

    private static final String ORIGINAL = "0123456789abcdef";

    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        // Fresh state per test, with a known original device ID.
        new File(context.getFilesDir(), "device_identity.state").delete();
        Settings.Secure.putString(context.getContentResolver(), Settings.Secure.ANDROID_ID, ORIGINAL);
    }

    @Test
    public void generatedIdsAreWellFormedAndUnique() {
        String first = DeviceIdentity.generateId();
        String second = DeviceIdentity.generateId();
        assertTrue(DeviceIdentity.isValidId(first));
        assertTrue(DeviceIdentity.isValidId(second));
        assertFalse(first.equals(second));
    }

    @Test
    public void malformedIdsAreRejected() {
        assertFalse(DeviceIdentity.isValidId(null));
        assertFalse(DeviceIdentity.isValidId(""));
        assertFalse(DeviceIdentity.isValidId("0123456789abcde"));   // too short
        assertFalse(DeviceIdentity.isValidId("0123456789abcdef0")); // too long
        assertFalse(DeviceIdentity.isValidId("0123456789abcdeg"));  // non-hex
        assertFalse(DeviceIdentity.beginChange(context, "not-an-id"));
        // A rejected change leaves the passthrough state untouched.
        assertFalse(DeviceIdentity.snapshot(context).hasCustom());
    }

    @Test
    public void defaultIsOriginalPassthrough() {
        DeviceIdentity.Snapshot snapshot = DeviceIdentity.snapshot(context);
        assertFalse(snapshot.hasCustom());
        assertEquals(ORIGINAL, snapshot.effectiveId());
        assertFalse(snapshot.awaitsApply());
    }

    @Test
    public void changeBecomesEffectiveImmediatelyButAwaitsApply() {
        String next = DeviceIdentity.generateId();
        assertTrue(DeviceIdentity.beginChange(context, next));
        DeviceIdentity.Snapshot snapshot = DeviceIdentity.snapshot(context);
        assertTrue(snapshot.hasCustom());
        // Settings shows the new ID at once (never the old one after a change)...
        assertEquals(next, snapshot.effectiveId());
        // ...but nothing has confirmed it inside the game yet.
        assertTrue(snapshot.awaitsApply());
    }

    @Test
    public void appliedMarkerClearsThePendingState() {
        String next = DeviceIdentity.generateId();
        assertTrue(DeviceIdentity.beginChange(context, next));
        DeviceIdentity.markApplied(context, next);
        DeviceIdentity.Snapshot snapshot = DeviceIdentity.snapshot(context);
        assertEquals(next, snapshot.effectiveId());
        assertEquals(next, snapshot.appliedId);
        assertFalse(snapshot.awaitsApply());
    }

    @Test
    public void uppercaseInputIsNormalized() {
        assertTrue(DeviceIdentity.beginChange(context, "0123456789ABCDEF"));
        assertEquals("0123456789abcdef", DeviceIdentity.snapshot(context).currentId);
    }

    @Test
    public void restoreReturnsToOriginalPassthrough() {
        assertTrue(DeviceIdentity.beginChange(context, DeviceIdentity.generateId()));
        assertTrue(DeviceIdentity.restoreOriginal(context));
        DeviceIdentity.Snapshot snapshot = DeviceIdentity.snapshot(context);
        assertFalse(snapshot.hasCustom());
        assertEquals(ORIGINAL, snapshot.effectiveId());
        assertFalse(snapshot.awaitsApply());
    }
}
