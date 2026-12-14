package com.google.android.flipendo.receiver.testing;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import com.google.android.flipendo.suspend.AllowedAppListManager;
import com.google.android.flipendo.suspend.SuspensionManager;


public final class ChangeAllowedAppListBroadcastReceiver extends BroadcastReceiver {
    static final String ACTION_ALLOW = "com.google.android.flipendo.ALLOW";
    static final String EXTRA_ALLOWED = "allowed";
    static final String EXTRA_PACKAGE_NAME = "package_name";

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (!Build.IS_ENG && !Build.IS_USERDEBUG) {
            Log.w("ChangeAllowedBR", "Works on the userdebug builds only");
            return;
        }
        if (!intent.getAction().equals(ACTION_ALLOW)) {
            Log.w("ChangeAllowedBR", "Received unexpected broadcast");
            return;
        }
        if (intent.getStringExtra(EXTRA_PACKAGE_NAME) == null) {
            Log.w("ChangeAllowedBR", "No package specified.");
            return;
        }
        String stringExtra = intent.getStringExtra(EXTRA_PACKAGE_NAME);
        boolean booleanExtra = intent.getBooleanExtra(EXTRA_ALLOWED, true);
        AllowedAppListManager.getInstance(context).setAllowedApp(stringExtra, booleanExtra);
        if (booleanExtra) {
            SuspensionManager.getInstance(context).unsuspend(stringExtra);
        }
    }
}
