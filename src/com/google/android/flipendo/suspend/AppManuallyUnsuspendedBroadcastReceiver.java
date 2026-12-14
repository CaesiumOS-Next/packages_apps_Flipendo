package com.google.android.flipendo.suspend;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.hardware.google.pixel.vendor.PixelAtoms$FlipendoAppUnsuspended$Type;
import android.util.Log;
import com.google.android.flipendo.logging.WestworldLogger;
import com.google.common.base.Preconditions;


public final class AppManuallyUnsuspendedBroadcastReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (!"android.intent.action.PACKAGE_UNSUSPENDED_MANUALLY".equals(intent.getAction())) {
            Log.w("AppManuallyUnsuspended", "Unknown action: " + intent.getAction());
            return;
        }
        String stringExtra = intent.getStringExtra("android.intent.extra.PACKAGE_NAME");
        if (stringExtra == null) {
            Log.w("AppManuallyUnsuspended", "No package name specified");
            return;
        }
        WestworldLogger.logFlipendoAppUnsuspended(stringExtra, context, PixelAtoms$FlipendoAppUnsuspended$Type.UNSUSPENDED);
        Log.i("AppManuallyUnsuspended", "Manually unsuspended ".concat(stringExtra));
        Preconditions.checkArgument(true);
        SuspensionManager.getInstance(context).queueResuspend(stringExtra);
    }
}
