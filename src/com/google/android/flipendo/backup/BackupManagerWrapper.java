package com.google.android.flipendo.backup;

import android.app.backup.BackupManager;
import android.content.Context;


public final class BackupManagerWrapper {
    private static BackupManagerWrapper sSingleton;
    private BackupManager mBackupManager;

    public static synchronized BackupManagerWrapper getInstance(Context context) {
        try {
            if (sSingleton == null) {
                sSingleton = new BackupManagerWrapper(context.getApplicationContext());
            }
        } catch (Throwable th) {
            throw th;
        }
        return sSingleton;
    }

    private BackupManagerWrapper(Context context) {
        this.mBackupManager = new BackupManager(context);
    }

    public void dataChanged() {
        this.mBackupManager.dataChanged();
    }

    public void setBackupManagerForTest(BackupManager backupManager) {
        this.mBackupManager = backupManager;
    }
}
