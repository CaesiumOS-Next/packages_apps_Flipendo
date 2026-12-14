package com.google.android.flipendo.settings;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;
import com.google.android.flipendo.InternalStateController;
import com.google.android.flipendo.appactivity.AppActivityManager;
import com.google.android.flipendo.utils.DeviceConfigUtils;


public abstract class SettingsInjector {
    public static final Class SETTINGS_ACTIVITY_CLASS = AllowedAppListSelectionActivity.class;

    public static void tryToUpdateSettingsInjection(Context context) {
        AppActivityManager appActivityManager = AppActivityManager.getInstance(context);
        boolean flipendoEnabled = DeviceConfigUtils.getFlipendoEnabled(context);
        Log.v("SettingsInjector", "Feature flag is set to " + flipendoEnabled);
        if (isUpdateNotNeeded(context, flipendoEnabled)) {
            Log.v("SettingsInjector", "Settings injection is up to date");
            return;
        }
        if (InternalStateController.getInstance(context).isFlipendoEnabled()) {
            Log.w("SettingsInjector", "Settings shouldn't be injected while Flipendo is running");
        } else {
            if (appActivityManager.isPackageInForeground("com.android.settings")) {
                Log.v("SettingsInjector", "Settings is in foreground won't change settings injection");
                return;
            }
            updateSettingsComponentState(context, flipendoEnabled ? 1 : 2);
            Log.v("SettingsInjector", "Settings injection updated, killing settings");
            appActivityManager.killBackgroundProcesses("com.android.settings");
        }
    }

    public static boolean isSettingsComponentEnabled(Context context) {
        PackageManager packageManager = context.getPackageManager();
        ComponentName componentName = new ComponentName(context, (Class<?>) SETTINGS_ACTIVITY_CLASS);
        boolean z = packageManager.getComponentEnabledSetting(componentName) == 1;
        boolean z2 = packageManager.getComponentEnabledSetting(componentName) == 0;
        Log.v("SettingsInjector", "Component " + componentName.toShortString() + ": is explicitly enabled = " + z + ", has default state = " + z2);
        return z || z2;
    }

    private static boolean isUpdateNotNeeded(Context context, boolean z) {
        return z == isSettingsComponentEnabled(context);
    }

    private static void updateSettingsComponentState(Context context, int i) {
        context.getPackageManager().setComponentEnabledSetting(new ComponentName(context, (Class<?>) SETTINGS_ACTIVITY_CLASS), i, 1);
    }
}
