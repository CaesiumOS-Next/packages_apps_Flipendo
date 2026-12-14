package com.google.android.flipendo.suspend;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.hardware.google.pixel.vendor.PixelAtoms$FlipendoUIElementAction$Action;
import android.hardware.google.pixel.vendor.PixelAtoms$FlipendoUIElementAction$UIElement;
import android.util.Log;
import com.google.android.flipendo.logging.WestworldLogger;


public final class KeepUnpausedBroadcastReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        String stringExtra = intent.getStringExtra("android.intent.extra.PACKAGE_NAME");
        if (stringExtra == null) {
            Log.w("KeepUnpausedBR", "No package name specified");
            return;
        }
        Log.i("KeepUnpausedBR", "Keeping unpaused: ".concat(stringExtra));
        if (stringExtra.equals("WORK_PROFILE")) {
            SuspensionManager.getInstance(context).keepWorkProfileUnpaused();
            WestworldLogger.logFlipendoUIElementAction(PixelAtoms$FlipendoUIElementAction$UIElement.NOTIFICATION_WORK_PROFILE_SUSPENSION, PixelAtoms$FlipendoUIElementAction$Action.KEEP_UNPAUSED_CLICKED);
        } else {
            SuspensionManager.getInstance(context).keepAppUnpaused(stringExtra);
        }
    }
}
