// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.supervisor;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;

import com.featurestic.mundo.core.MundoEngine;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Lightweight process-initialization provider used to load the virtual app
 * registry early (for example when the host process is started in the
 * background by a supervisor component).
 */
public class MundoSupervisorProvider extends ContentProvider {

    @Override
    public boolean onCreate() {
        if (getContext() == null) {
            return true;
        }
        MundoEngine.attachBaseContext(getContext());
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection,
                      String[] selectionArgs) {
        return 0;
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
