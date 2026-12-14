package com.google.android.flipendo.receiver.testing;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import com.airbnb.lottie.parser.JsonUtils$$ExternalSyntheticBUOutline0;
import com.google.android.flipendo.suspend.SuspensionManager;
import java.util.Locale;
import okio.Buffer$$ExternalSyntheticBUOutline3;


public final class ChangeAppPauseBroadcastReceiver extends BroadcastReceiver {
    static final String ACTION_PAUSE = "com.google.android.flipendo.PAUSE";
    static final String ACTION_UNPAUSE = "com.google.android.flipendo.UNPAUSE";
    static final String EXTRA_PACKAGE_NAME = "package_name";
    static final String EXTRA_START_TIMER = "start_timer";

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (!Build.IS_ENG && !Build.IS_USERDEBUG) {
            Log.w("ChangeAppPauseBR", "Works on the userdebug builds only");
            return;
        }
        if (!ACTION_PAUSE.equals(intent.getAction()) && !ACTION_UNPAUSE.equals(intent.getAction())) {
            JsonUtils$$ExternalSyntheticBUOutline0.m("Unknown action ", intent.getAction());
            return;
        }
        if (intent.getStringExtra(EXTRA_PACKAGE_NAME) == null) {
            Buffer$$ExternalSyntheticBUOutline3.m("No package specified");
            return;
        }
        String stringExtra = intent.getStringExtra(EXTRA_PACKAGE_NAME);
        if (ACTION_PAUSE.equals(intent.getAction())) {
            SuspensionManager.getInstance(context).suspend(stringExtra);
            return;
        }
        SuspensionManager.getInstance(context).unsuspend(stringExtra);
        if (intent.getStringExtra(EXTRA_START_TIMER) == null || !intent.getStringExtra(EXTRA_START_TIMER).toLowerCase(Locale.ROOT).equals("true")) {
            return;
        }
        SuspensionManager.getInstance(context).queueResuspend(stringExtra);
    }
}
