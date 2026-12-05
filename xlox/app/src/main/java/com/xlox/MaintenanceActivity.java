package com.xlox;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.xlox.ui.Ui;

/** Read-only service notice. No route to sign-in or other in-app actions. */
public class MaintenanceActivity extends AppCompatActivity {
    public static final String EXTRA_MESSAGE = "maintenance_message";
    public static final String EXTRA_ETA = "maintenance_eta";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Ui.edgeToEdge(this);
        setContentView(R.layout.activity_maintenance);
        View root = findViewById(R.id.maintenanceRoot);
        final int pad = getResources().getDimensionPixelSize(R.dimen.screen_padding);
        Ui.onInsets(root, (bars, bottom, ime) ->
                root.setPadding(pad + bars.left, pad + bars.top, pad + bars.right, pad + bottom));
        String message = getIntent().getStringExtra(EXTRA_MESSAGE);
        String eta = getIntent().getStringExtra(EXTRA_ETA);
        TextView messageView = findViewById(R.id.maintenanceMessage);
        messageView.setText(message == null || message.trim().isEmpty()
                ? getString(R.string.maintenance_default_message) : message);
        boolean hasEta = eta != null && !eta.trim().isEmpty();
        findViewById(R.id.maintenanceEtaGroup).setVisibility(hasEta ? View.VISIBLE : View.GONE);
        ((TextView) findViewById(R.id.maintenanceEta)).setText(hasEta ? eta : "");
        ((TextView) findViewById(R.id.maintenanceNote)).setText(hasEta
                ? R.string.maintenance_estimate_note : R.string.maintenance_no_estimate);
    }

    @Override public void onBackPressed() {
        finishAffinity();
    }
}
