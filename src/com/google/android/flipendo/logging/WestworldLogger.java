package com.google.android.flipendo.logging;

import android.content.Context;
import android.provider.Settings;
import com.google.android.flipendo.settings.SettingsController;

/** Statsd reporting is removed: this tree has no definitions for the Flipendo atoms. */
public abstract class WestworldLogger {

    public enum FlipendoEnabledType {
        BOOT_COMPLETED,
        NORMAL
    }

    public static void logFlipendoEnabledAtom(boolean enabled, FlipendoEnabledType type) {}

    public static void logWorkProfilePreferenceChange(boolean enabled) {}

    public static void logFlipendoEssentialAppsChange(boolean added, String pkg, Context context, int count) {}

    public static void logFlipendoAppUnsuspended(String pkg, Context context, PixelAtoms.FlipendoAppUnsuspended.Type type) {}

    public static void logWorkProfileTurnedOff(PixelAtoms.FlipendoWorkProfileTurnedOff.Type type) {}

    public static void logFlipendoUIElementAction(PixelAtoms.FlipendoUIElementAction.UIElement element, PixelAtoms.FlipendoUIElementAction.Action action) {}

    public static void logFlipendoUpdateTimeElapsed(boolean enabled, long time) {}

    // Not logging: this changes a system setting, so it stays.
    public static void storeFlipendoSavingsMode(Context context, SettingsController.SavingsMode savingsMode) {
        Settings.Secure.putString(context.getContentResolver(), "extra_automatic_power_save_mode", savingsMode.getKeyString(context));
    }
}
