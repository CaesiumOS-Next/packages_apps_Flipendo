package com.google.android.flipendo.receiver;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.google.android.flipendo.workprofile.WorkProfileManagerImpl;


public final class TurnOnWorkProfileBroadcastReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (!"com.google.android.flipendo.receiver.WORK_PROF_ON".equals(intent.getAction())) {
            Log.w("WorkProfileBR", "Unknown action: " + intent.getAction());
            return;
        }
        WorkProfileManagerImpl.getInstance(context).turnOnWorkProfile(true);
    }

    public static PendingIntent getPendingIntent(Context context) {
        return PendingIntent.getBroadcast(context.getApplicationContext(), "com.google.android.flipendo.receiver.WORK_PROF_ON".hashCode(), new Intent("com.google.android.flipendo.receiver.WORK_PROF_ON").setClass(context, TurnOnWorkProfileBroadcastReceiver.class).setPackage(context.getPackageName()).setFlags(268435456), 201326592);
    }
}
