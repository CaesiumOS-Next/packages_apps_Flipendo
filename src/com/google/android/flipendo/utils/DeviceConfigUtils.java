package com.google.android.flipendo.utils;

import android.content.Context;
import android.provider.DeviceConfig;
import android.util.Log;
import com.google.android.flipendo.R;
import com.google.android.flipendo.settings.SettingsController;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;


public abstract class DeviceConfigUtils {
    public static final String FLAG_ESSENTIAL_APPS = "essential_apps";
    public static final String FLAG_FLIPENDO_ENABLED = "flipendo_enabled_launch";
    public static final String FLAG_GRAYSCALE_ENABLED = "grayscale_enabled_launch";
    public static final String FLAG_IS_ASK_FEATURE_ENABLED = "is_ask_feature_enabled_launch";
    static final String FLAG_LEVER_HOTSPOT_ENABLED = "lever_hotspot_enabled_launch";
    public static final String FLAG_LEVER_WORK_PROFILE_ENABLED = "lever_work_profile_enabled_launch";
    public static final String FLAG_PROMO_SHOWN_LIMIT = "promo_shown_limit";
    public static final String FLAG_RESUSPEND_DELAY_MINUTES = "resuspend_delay_minutes";
    static final String FLAG_WORK_PROFILE_TAB_ENABLED = "work_profile_tab_enabled";
    public static final String NAMESPACE = "flipendo";

    public static boolean getFlipendoEnabled(Context context) {
        return DeviceConfig.getBoolean(NAMESPACE, FLAG_FLIPENDO_ENABLED, context.getResources().getBoolean(R.bool.default_flipendo_enabled_flag));
    }

    public static SettingsController.SavingsMode getDefaultSavingsMode() {
        String string = DeviceConfig.getString(NAMESPACE, "default_savings_mode_launch", "mild");
        String lowerCase = string.toLowerCase(Locale.ROOT);
        lowerCase.hashCode();
        switch (lowerCase) {
            case "ask":
                return SettingsController.SavingsMode.ASK;
            case "mild":
                return SettingsController.SavingsMode.MILD;
            case "aggressive":
                return SettingsController.SavingsMode.AGGRESSIVE;
            default:
                Log.e("DeviceConfigUtils", "Incorrect default savings mode flag ".concat(string));
                Log.d("DeviceConfigUtils", "Defaulting to mild");
                return SettingsController.SavingsMode.MILD;
        }
    }

    public static boolean getIsAskEveryTimeFeatureEnabled() {
        return DeviceConfig.getBoolean(NAMESPACE, FLAG_IS_ASK_FEATURE_ENABLED, true);
    }

    public static boolean getIsWorkProfileLeverEnabled() {
        return DeviceConfig.getBoolean(NAMESPACE, FLAG_LEVER_WORK_PROFILE_ENABLED, true);
    }

    public static boolean getIsGrayscaleEnabled() {
        return DeviceConfig.getBoolean(NAMESPACE, FLAG_GRAYSCALE_ENABLED, true);
    }

    public static List getAdditionalEssentialApps() {
        String string = DeviceConfig.getString(NAMESPACE, FLAG_ESSENTIAL_APPS, "");
        if (Strings.isNullOrEmpty(string)) {
            return ImmutableList.of();
        }
        return Arrays.asList(string.split(","));
    }

    public static int getResuspendDelayMinutes() {
        return DeviceConfig.getInt(NAMESPACE, FLAG_RESUSPEND_DELAY_MINUTES, 5);
    }

    public static boolean getDisableBleScanningLeverEnabled() {
        return DeviceConfig.getBoolean(NAMESPACE, "lever_ble_scanning_enabled_launch", true);
    }

    public static boolean getIsHotspotLeverEnabled() {
        return DeviceConfig.getBoolean(NAMESPACE, FLAG_LEVER_HOTSPOT_ENABLED, true);
    }

    public static boolean getDisableWifiScanningLeverEnabled() {
        return DeviceConfig.getBoolean(NAMESPACE, "lever_wifi_scanning_enabled_launch", true);
    }

    public static boolean getReduceScreenOffTimeoutEnabled() {
        return DeviceConfig.getBoolean(NAMESPACE, "lever_screen_off_timeout_enabled_launch", true);
    }

    public static String getScreenOffTimeoutMillis() {
        return DeviceConfig.getString(NAMESPACE, "screen_off_timeout", "30000");
    }

    public static ImmutableSet getAppsAllowedToUseApi() {
        String string = DeviceConfig.getString(NAMESPACE, "package_names_allowed_to_use_api", "");
        if (Strings.isNullOrEmpty(string)) {
            return ImmutableSet.of();
        }
        return ImmutableSet.copyOf(string.split(","));
    }

    public static boolean isWorkProfileTabEnabled() {
        return DeviceConfig.getBoolean(NAMESPACE, FLAG_WORK_PROFILE_TAB_ENABLED, false);
    }
}
