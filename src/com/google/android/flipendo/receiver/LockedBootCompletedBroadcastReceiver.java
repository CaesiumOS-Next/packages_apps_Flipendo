package com.google.android.flipendo.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.android.settingslib.fuelgauge.BatteryUtils;
import com.google.android.flipendo.BatterySaverManager;
import com.google.android.flipendo.InternalStateController;
import com.google.android.flipendo.settings.SettingsController;
import com.google.android.flipendo.settings.SettingsInjector;


public final class LockedBootCompletedBroadcastReceiver extends BroadcastReceiver {
    ReceiverHandoverDelegate mReceiverHandoverDelegate;

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        Log.d("LockedBootComplete", "onReceive starting ... ");
        if (!"android.intent.action.LOCKED_BOOT_COMPLETED".equals(intent.getAction())) {
            Log.w("LockedBootComplete", "Unknown action for LockedBootCompletedBroadcastReceiver: " + intent.getAction());
            return;
        }
        Log.v("LockedBootComplete", "Received: " + intent);
        SettingsInjector.tryToUpdateSettingsInjection(context);
        BatterySaverManager.getInstance(context).ifPresent(manager -> ((BatterySaverManager) manager).removeAskSavingModeIfNeeded());
        if (BatteryUtils.isAdditionalProfile(context)) {
            Log.v("LockedBootComplete", "Triggered inside an additional profile, no-op ... ");
            return;
        }
        InternalStateController.getInstance(context).clearAllResuspensionStorage();
        SettingsController.getInstance(context).clearTerminatorModeStorage();
        ReceiverHandoverDelegate receiverHandoverDelegate = new ReceiverHandoverDelegate(((BatterySaverManager) BatterySaverManager.getInstance(context).get()).updateState("LockedBootComplete"));
        this.mReceiverHandoverDelegate = receiverHandoverDelegate;
        receiverHandoverDelegate.onReceive(this, context);
    }
}
