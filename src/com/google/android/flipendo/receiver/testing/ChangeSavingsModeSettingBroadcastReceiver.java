package com.google.android.flipendo.receiver.testing;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import com.google.android.flipendo.BatterySaverManager;
import com.google.android.flipendo.receiver.ReceiverHandoverDelegate;
import com.google.android.flipendo.settings.SettingsController;


public final class ChangeSavingsModeSettingBroadcastReceiver extends BroadcastReceiver {
    static final String ACTION_SET_MODE = "com.google.android.flipendo.SET_MODE";
    static final String EXTRA_MODE = "mode";
    static final String EXTRA_MODE_AGGRESSIVE = "aggressive";
    static final String EXTRA_MODE_ASK = "ask";
    static final String EXTRA_MODE_MILD = "mild";
    ReceiverHandoverDelegate mReceiverHandoverDelegate;

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (!Build.IS_ENG && !Build.IS_USERDEBUG) {
            Log.w("TestingModeBR", "Works on the userdebug builds only");
            return;
        }
        if (!intent.getAction().equals(ACTION_SET_MODE)) {
            Log.w("TestingModeBR", "Unexpected SET_MODE broadcast: " + intent.getAction());
            return;
        }
        if (!BatterySaverManager.getInstance(context).isPresent()) {
            Log.w("TestingModeBR", "Works on main profile context only");
            return;
        }
        String stringExtra = intent.getStringExtra(EXTRA_MODE);
        if (stringExtra == null) {
            Log.w("TestingModeBR", "No savings mode specified");
            return;
        }
        stringExtra.hashCode();
        switch (stringExtra) {
            case "ask":
                Log.v("TestingModeBR", "Setting ask mode");
                SettingsController.getInstance(context).setSavingsMode(SettingsController.SavingsMode.ASK);
                break;
            case "mild":
                Log.v("TestingModeBR", "Setting mild mode");
                SettingsController.getInstance(context).setSavingsMode(SettingsController.SavingsMode.MILD);
                break;
            case "aggressive":
                Log.v("TestingModeBR", "Setting extreme mode");
                SettingsController.getInstance(context).setSavingsMode(SettingsController.SavingsMode.AGGRESSIVE);
                break;
            default:
                Log.w("TestingModeBR", "Unknown power savings mode");
                break;
        }
        ReceiverHandoverDelegate receiverHandoverDelegate = new ReceiverHandoverDelegate(((BatterySaverManager) BatterySaverManager.getInstance(context).get()).updateState("TestingModeBR"));
        this.mReceiverHandoverDelegate = receiverHandoverDelegate;
        receiverHandoverDelegate.onReceive(this, context);
    }
}
