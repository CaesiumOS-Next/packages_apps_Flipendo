package com.google.android.flipendo.workprofile;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.google.android.flipendo.suspend.SuspensionManager;


public final class WorkProfileTurnedOnBroadcastReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        Log.i("WorkProfileBR", "onReceive");
        SuspensionManager.getInstance(context).onWorkProfileTurnedOn();
    }
}
