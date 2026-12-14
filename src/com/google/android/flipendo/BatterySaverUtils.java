package com.google.android.flipendo;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;


abstract class BatterySaverUtils {
    static final String ACTION_SAVER_STATE_UPDATE = "com.google.android.flipendo.ACTION_SAVER_STATE_UPDATE";
    static final String KEY_EXTREME_SAVE_SATE = "extreme_save_state";
    static final String KEY_POWER_SAVE_STATE = "power_save_state";
    static final String PERMISSION_SAVER_STATE_UPDATE = "com.google.android.flipendo.SAVER_STATE_UPDATE";

    static void sendUpdateIntent(Context context, boolean z, boolean z2) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        boolean z3 = sharedPreferences.getBoolean(KEY_POWER_SAVE_STATE, false);
        boolean z4 = sharedPreferences.getBoolean(KEY_EXTREME_SAVE_SATE, false);
        if (z == z3 && z2 == z4) {
            return;
        }
        updateSharedPreferences(context, z, z2);
        context.sendBroadcast(new Intent().setAction(ACTION_SAVER_STATE_UPDATE).setPackage("com.google.android.apps.turbo").putExtra(KEY_POWER_SAVE_STATE, z ? 1 : 0).putExtra(KEY_EXTREME_SAVE_SATE, z2 ? 1 : 0), PERMISSION_SAVER_STATE_UPDATE);
        Log.d("BatterySaverUtils", "sendUpdateIntent: " + z + "/" + z2);
    }

    static void updateSharedPreferences(Context context, boolean z, boolean z2) {
        getSharedPreferences(context).edit().putBoolean(KEY_POWER_SAVE_STATE, z).putBoolean(KEY_EXTREME_SAVE_SATE, z2).commit();
    }

    private static SharedPreferences getSharedPreferences(Context context) {
        return context.createDeviceProtectedStorageContext().getSharedPreferences("saver_states_preferences", 0);
    }
}
