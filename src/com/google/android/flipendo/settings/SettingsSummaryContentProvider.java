package com.google.android.flipendo.settings;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;


public final class SettingsSummaryContentProvider extends ContentProvider {
    static final String GET_SUMMARY_METHOD_NAME = "getSummary";
    static final String META_DATA_PREFERENCE_SUMMARY = "com.android.settings.summary";

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        return true;
    }

    @Override // android.content.ContentProvider
    public Bundle call(String str, String str2, Bundle bundle) {
        if (!GET_SUMMARY_METHOD_NAME.equals(str)) {
            return null;
        }
        Bundle bundle2 = new Bundle();
        bundle2.putString(META_DATA_PREFERENCE_SUMMARY, SettingsController.getInstance(getContext()).getModeTitle());
        return bundle2;
    }

    @Override // android.content.ContentProvider
    public Cursor query(Uri uri, String[] strArr, String str, String[] strArr2, String str2) {
        throw new UnsupportedOperationException();
    }

    @Override // android.content.ContentProvider
    public String getType(Uri uri) {
        throw new UnsupportedOperationException();
    }

    @Override // android.content.ContentProvider
    public Uri insert(Uri uri, ContentValues contentValues) {
        throw new UnsupportedOperationException();
    }

    @Override // android.content.ContentProvider
    public int delete(Uri uri, String str, String[] strArr) {
        throw new UnsupportedOperationException();
    }

    @Override // android.content.ContentProvider
    public int update(Uri uri, ContentValues contentValues, String str, String[] strArr) {
        throw new UnsupportedOperationException();
    }
}
