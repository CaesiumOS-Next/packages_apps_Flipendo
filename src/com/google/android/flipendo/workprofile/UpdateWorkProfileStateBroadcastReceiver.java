package com.google.android.flipendo.workprofile;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.google.android.flipendo.InternalState;
import com.google.android.flipendo.InternalStateController;
import com.google.android.flipendo.suspend.SuspensionManager;


public final class UpdateWorkProfileStateBroadcastReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if ("com.google.android.flipendo.workprofile.UPDATE".equals(intent.getAction())) {
            update(context);
            return;
        }
        Log.w("WorkProfileBR", "Unknown action: " + intent.getAction());
    }

    private void update(Context context) {
        if (InternalStateController.getInstance(context).getState().equals(InternalState.ENABLED)) {
            Log.i("WorkProfileBR", "updating work profile state");
            SuspensionManager.getInstance(context).updateWorkProfileState();
        } else {
            Log.i("WorkProfileBR", "not updating work profile state");
        }
    }
}
