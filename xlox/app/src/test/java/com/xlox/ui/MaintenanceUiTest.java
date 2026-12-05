package com.xlox.ui;

import static org.junit.Assert.*;
import android.app.Application;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.xlox.MaintenanceActivity;
import com.xlox.R;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = {21,28}, qualifiers = "w360dp-h800dp-mdpi")
public class MaintenanceUiTest {
    private void verifyNoActions(View view) {
        assertFalse(view.isClickable());
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i=0;i<group.getChildCount();i++) verifyNoActions(group.getChildAt(i));
        }
    }
    @Test public void noticeIsReadOnlyAndShowsSuppliedText() {
        Intent intent = new Intent();
        intent.putExtra(MaintenanceActivity.EXTRA_MESSAGE, "Planned work");
        intent.putExtra(MaintenanceActivity.EXTRA_ETA, "6 PM IST");
        ActivityController<MaintenanceActivity> c = Robolectric.buildActivity(MaintenanceActivity.class, intent).setup();
        MaintenanceActivity a = c.get();
        assertEquals("Planned work", ((TextView)a.findViewById(R.id.maintenanceMessage)).getText().toString());
        assertEquals("6 PM IST", ((TextView)a.findViewById(R.id.maintenanceEta)).getText().toString());
        assertEquals(View.VISIBLE, a.findViewById(R.id.maintenanceEtaGroup).getVisibility());
        verifyNoActions(a.findViewById(R.id.maintenanceRoot));
        c.pause().stop().destroy();
    }
    @Test public void noEtaDoesNotInventATime() {
        ActivityController<MaintenanceActivity> c = Robolectric.buildActivity(MaintenanceActivity.class).setup();
        assertEquals(View.GONE, c.get().findViewById(R.id.maintenanceEtaGroup).getVisibility());
        c.pause().stop().destroy();
    }
}
