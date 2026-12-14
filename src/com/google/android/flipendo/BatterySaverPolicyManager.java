package com.google.android.flipendo;

import android.app.WallpaperManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.display.DisplayManager;
import android.os.BatterySaverPolicyConfig;
import android.os.PowerManager;
import android.util.Log;
import android.view.Display;
import com.google.android.flipendo.api_wrapper.DisplayManagerWrapper;
import com.google.android.flipendo.api_wrapper.DisplayManagerWrapperImpl;
import com.google.android.flipendo.bugreport.HistoricalLogUtil;


final class BatterySaverPolicyManager {
    private static BatterySaverPolicyManager sSingleton;
    private final Context mContext;
    private DisplayManagerWrapper mDisplayManagerWrapper;
    private final PowerManager mPowerManager;
    private final WallpaperManager mWallpaperManager;

    static synchronized BatterySaverPolicyManager getInstance(Context context) {
        try {
            if (sSingleton == null) {
                sSingleton = new BatterySaverPolicyManager(context.getApplicationContext());
            }
        } catch (Throwable th) {
            throw th;
        }
        return sSingleton;
    }

    static void reset() {
        sSingleton = null;
    }

    private BatterySaverPolicyManager(Context context) {
        this.mContext = context;
        DisplayManager displayManager = (DisplayManager) context.getSystemService(DisplayManager.class);
        this.mDisplayManagerWrapper = displayManager != null ? new DisplayManagerWrapperImpl(displayManager) : null;
        this.mPowerManager = (PowerManager) context.getSystemService(PowerManager.class);
        this.mWallpaperManager = WallpaperManager.getInstance(context);
    }

    void overrideBatterySaverPolicyForEBS() {
        Log.d("BatterySaverPolicyManager", "overrideBatterySaverPolicyForEBS");
        setWallpaperDimEnabled(true);
        setAllExternalDisplaysDisabled();
        BatterySaverPolicyConfig fullPowerSavePolicy = this.mPowerManager.getFullPowerSavePolicy();
        int soundTriggerMode = fullPowerSavePolicy.getSoundTriggerMode();
        if (soundTriggerMode != 2) {
            saveSoundTriggerMode(soundTriggerMode);
        }
        updateFullPowerSavePolicy(fullPowerSavePolicy, 2);
        Log.v("BatterySaverPolicyManager", String.format("disableSoundTrigger() from %d to %d", Integer.valueOf(soundTriggerMode), 2));
    }

    void overrideBatterySaverPolicy() {
        Log.d("BatterySaverPolicyManager", "overrideBatterySaverPolicy");
        setWallpaperDimEnabled(true);
    }

    void restoreBatterySaverPolicy() {
        Log.d("BatterySaverPolicyManager", "restoreBatterySaverPolicy");
        setWallpaperDimEnabled(false);
        BatterySaverPolicyConfig fullPowerSavePolicy = this.mPowerManager.getFullPowerSavePolicy();
        int soundTriggerMode = fullPowerSavePolicy.getSoundTriggerMode();
        if (soundTriggerMode != 2) {
            saveSoundTriggerMode(-1);
            Log.v("BatterySaverPolicyManager", "sound trigger mode is already reset by others!");
            return;
        }
        int i = getSharedPreferences().getInt("sound_trigger_mode_key", -1);
        if (i == -1) {
            Log.v("BatterySaverPolicyManager", "there is no valid sound trigger mode in the preference!");
            return;
        }
        saveSoundTriggerMode(-1);
        updateFullPowerSavePolicy(fullPowerSavePolicy, i);
        Log.v("BatterySaverPolicyManager", String.format("restoreSoundTrigger() from %d to %d", Integer.valueOf(soundTriggerMode), Integer.valueOf(i)));
    }

    SharedPreferences getSharedPreferences() {
        return this.mContext.createDeviceProtectedStorageContext().getSharedPreferences("battery_saver_policy_preference", 0);
    }

    void setAllExternalDisplaysDisabled() {
        DisplayManagerWrapper displayManagerWrapper = this.mDisplayManagerWrapper;
        if (displayManagerWrapper == null) {
            return;
        }
        for (Display display : displayManagerWrapper.getDisplays()) {
            if (display.getType() == 2) {
                this.mDisplayManagerWrapper.disableConnectedDisplay(display.getDisplayId());
            }
        }
    }

    void overrideDisplayManagerWrapper(DisplayManagerWrapper displayManagerWrapper) {
        this.mDisplayManagerWrapper = displayManagerWrapper;
    }

    private void updateFullPowerSavePolicy(BatterySaverPolicyConfig batterySaverPolicyConfig, int i) {
        this.mPowerManager.setFullPowerSavePolicy(new BatterySaverPolicyConfig.Builder(batterySaverPolicyConfig).setSoundTriggerMode(i).build());
    }

    private void saveSoundTriggerMode(int i) {
        if (getSharedPreferences().edit().putInt("sound_trigger_mode_key", i).commit()) {
            return;
        }
        Log.wtf("BatterySaverPolicyManager", String.format("failed to commit sound trigger mode:%d", Integer.valueOf(i)));
    }

    private void setWallpaperDimEnabled(boolean z) {
        WallpaperManager wallpaperManager = this.mWallpaperManager;
        if (wallpaperManager != null) {
            wallpaperManager.setWallpaperDimAmount(z ? 0.4f : 0.0f);
            HistoricalLogUtil.logWallpaperDimEvent(this.mContext, z);
            Log.d("BatterySaverPolicyManager", "setWallpaperDimEnabled: " + z);
        }
    }
}
