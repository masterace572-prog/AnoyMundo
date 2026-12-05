package com.xlox.utils;

import static org.junit.Assert.*;
import android.app.Application;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.json.JSONException;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 28)
public class ServiceStatusTest {
    @Test public void activeNoticeIncludesMessageAndEta() throws Exception {
        ServiceStatus s = ServiceStatus.parse("{\"ok\":true,\"maintenance\":true,\"message\":\"Maintenance\",\"expected_end_label\":\"6 PM IST\"}");
        assertTrue(s.maintenance);
        assertEquals("Maintenance", s.message);
        assertEquals("6 PM IST", s.expectedEndLabel);
    }
    @Test public void operationalAndMissingEta() throws Exception {
        ServiceStatus s = ServiceStatus.parse("{\"ok\":true,\"maintenance\":false,\"expected_end_label\":null}");
        assertFalse(s.maintenance);
        assertEquals("", s.expectedEndLabel);
    }
    @Test(expected = JSONException.class) public void rejectsMissingMaintenanceState() throws Exception {
        ServiceStatus.parse("{\"ok\":true}");
    }
    @Test(expected = JSONException.class) public void rejectsUnsuccessfulResponse() throws Exception {
        ServiceStatus.parse("{\"ok\":false,\"maintenance\":false}");
    }
}
