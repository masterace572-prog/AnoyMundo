package com.xlox.utils;

import android.content.Context;
import com.xlox.BuildConfig;
import com.xlox.R;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.ProtocolException;

/** Read-only, uncached service availability; never interprets a failed lookup as online. */
public final class ServiceStatus {
    public final boolean maintenance;
    public final String message;
    public final String expectedEndLabel;

    public ServiceStatus(boolean maintenance, String message, String expectedEndLabel) {
        this.maintenance = maintenance;
        this.message = message == null ? "" : message;
        this.expectedEndLabel = expectedEndLabel == null ? "" : expectedEndLabel;
    }

    static ServiceStatus parse(String body) throws JSONException {
        JSONObject json = new JSONObject(body);
        if (!Boolean.TRUE.equals(json.opt("ok")) || !(json.opt("maintenance") instanceof Boolean)) {
            throw new JSONException("Invalid service status");
        }
        return new ServiceStatus(json.getBoolean("maintenance"),
                json.isNull("message") ? "" : json.optString("message", ""),
                json.isNull("expected_end_label") ? "" : json.optString("expected_end_label", ""));
    }

    public static ServiceStatus fetch(Context context, UpdateRequest request) throws UpdateException {
        Context app = context.getApplicationContext();
        try (UpdateRequest operation = request) {
            operation.begin(5000L);
            if (!Net.isOnline(app)) throw new UpdateException(app.getString(R.string.net_offline), true);
            String url = BuildConfig.PANEL_BASE_URL.replaceAll("/+$", "") + "/api/service-status";
            HttpURLConnection connection = LibraryHttp.open(url, "application/json", "Android service status", true, operation);
            if (connection.getResponseCode() != 200) throw new ProtocolException("Service status unavailable");
            String body;
            try (InputStream in = connection.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[2048];
                int n;
                while ((n = in.read(buffer)) != -1) {
                    operation.check();
                    out.write(buffer, 0, n);
                    if (out.size() > 8192) throw new ProtocolException("Service status too large");
                }
                body = out.toString("UTF-8");
            }
            operation.check();
            return parse(body);
        } catch (IOException | JSONException e) {
            throw new UpdateException(app.getString(R.string.maintenance_status_unavailable), true, e);
        }
    }
}
