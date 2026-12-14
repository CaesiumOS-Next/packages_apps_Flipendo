package com.google.android.flipendo.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.UserManager;
import android.util.Log;
import com.android.settingslib.fuelgauge.BatteryUtils;
import com.google.android.flipendo.BatterySaverManager;
import com.google.android.flipendo.bugreport.HistoricalLogUtil;
import com.google.android.flipendo.settings.SettingsInjector;


public final class PowerSaveModeChangedBroadcastReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(final Context context, final Intent intent) {
        AsyncTask.execute(new Runnable() { // from class: com.google.android.flipendo.receiver.PowerSaveModeChangedBroadcastReceiver$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                HistoricalLogUtil.logIntent(context, intent);
            }
        });
        if (!"android.os.action.POWER_SAVE_MODE_CHANGED".equals(intent.getAction())) {
            Log.e("PowerSaveModeChangedBR", "Unknown action for PowerSaveModeChangedBroadcastReceiver: " + intent.getAction());
            return;
        }
        Log.v("PowerSaveModeChangedBR", "Received: " + intent);
        SettingsInjector.tryToUpdateSettingsInjection(context);
        if (BatteryUtils.isAdditionalProfile(context)) {
            Log.v("PowerSaveModeChangedBR", "Triggered inside an additional profile, no-op ... ");
            return;
        }
        Log.v("PowerSaveModeChangedBR", "Device is in direct boot mode: " + (!((UserManager) context.getSystemService(UserManager.class)).isUserUnlocked()));
        new ReceiverHandoverDelegate(((BatterySaverManager) BatterySaverManager.getInstance(context).get()).updateState("PowerSaveModeChangedBR")).onReceive(this, context);
    }
}
