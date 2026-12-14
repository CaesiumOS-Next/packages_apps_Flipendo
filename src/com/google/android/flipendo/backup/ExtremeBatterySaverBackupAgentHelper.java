package com.google.android.flipendo.backup;

import android.app.backup.BackupAgentHelper;
import android.app.backup.SharedPreferencesBackupHelper;
import android.content.Context;


public final class ExtremeBatterySaverBackupAgentHelper extends BackupAgentHelper {
    private static final String PREFS_BACKUP_KEY_ALLOW_LIST = "pref_helper_flipendo_allow_list";
    private static final String PREFS_BACKUP_KEY_SETTINGS = "pref_helper_flipendo_settings";

    @Override // android.app.backup.BackupAgent
    public void onCreate() {
        Context contextCreateDeviceProtectedStorageContext = createDeviceProtectedStorageContext();
        addHelper(PREFS_BACKUP_KEY_SETTINGS, new SharedPreferencesBackupHelper(contextCreateDeviceProtectedStorageContext, "settings_preferences"));
        addHelper(PREFS_BACKUP_KEY_ALLOW_LIST, new SharedPreferencesBackupHelper(contextCreateDeviceProtectedStorageContext, "allowed_app_list_preferences"));
    }
}
