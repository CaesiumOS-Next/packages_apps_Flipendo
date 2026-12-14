package com.google.android.flipendo.suspend;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.google.android.flipendo.InternalStateController;


public final class UpdateResuspendStateBroadcastReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if ("com.google.android.flipendo.suspend.UPDATE".equals(intent.getAction())) {
            updateState(context, intent);
        } else {
            if ("com.google.android.flipendo.suspend.CLEANUP".equals(intent.getAction())) {
                cleanUpMissedResuspensionTriggers(context);
                return;
            }
            Log.w("UpdateStateBR", "Unknown action: " + intent.getAction());
        }
    }

    private void updateState(Context context, Intent intent) {
        String stringExtra = intent.getStringExtra("android.intent.extra.PACKAGE_NAME");
        if (stringExtra == null) {
            Log.w("UpdateStateBR", "No package name specified");
        } else {
            Log.i("UpdateStateBR", "updating state for ".concat(stringExtra));
            SuspensionManager.getInstance(context).updateResuspendState(stringExtra);
        }
    }

    private void cleanUpMissedResuspensionTriggers(Context context) {
        if (InternalStateController.getInstance(context).isFlipendoEnabled()) {
            Log.i("UpdateStateBR", "cleaning up");
            SuspensionManager.getInstance(context).cleanUpMissedResuspensionTriggers();
        } else {
            Log.w("UpdateStateBR", "not cleaning up ");
        }
    }
}
