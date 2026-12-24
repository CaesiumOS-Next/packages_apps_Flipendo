package com.google.android.flipendo.levers;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.android.flipendo.utils.DeviceConfigUtils;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class SettingsLevers {
    private static SettingsLevers sSingleton;
    private final ImmutableList mLevers;

    public static synchronized SettingsLevers getInstance(Context context) {
        try {
            if (sSingleton == null) {
                sSingleton = new SettingsLevers(context.getApplicationContext());
            }
        } catch (Throwable th) {
            throw th;
        }
        return sSingleton;
    }

    private SettingsLevers(Context context) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        Predicate predicateBooleanSupplierToPredicate = SettingsLever.booleanSupplierToPredicate(() -> DeviceConfigUtils.getDisableBleScanningLeverEnabled());
        Supplier supplier = () -> "0";
        SettingsLever.Namespace namespace = SettingsLever.Namespace.GLOBAL;
        SettingsLever.OriginalLocation originalLocation = SettingsLever.OriginalLocation.FLIPENDO_SETTINGS;
        this.mLevers = ImmutableList.of((Object) new SettingsLever(context, "ble_scan_always_enabled", predicateBooleanSupplierToPredicate, supplier, namespace, originalLocation, sharedPreferences), (Object) new SettingsLever(context, "wifi_scan_always_enabled", SettingsLever.booleanSupplierToPredicate(() -> DeviceConfigUtils.getDisableWifiScanningLeverEnabled()), () -> "0", namespace, originalLocation, sharedPreferences), (Object) new SettingsLever(context, "screen_off_timeout", SettingsLever.booleanSupplierToPredicate(() -> DeviceConfigUtils.getReduceScreenOffTimeoutEnabled()).and(SettingsLever.checkGreaterThanPredicate(() -> DeviceConfigUtils.getScreenOffTimeoutMillis())), () -> DeviceConfigUtils.getScreenOffTimeoutMillis(), SettingsLever.Namespace.SYSTEM, SettingsLever.OriginalLocation.DEVICE_SETTINGS, sharedPreferences));
    }

    public void enableLowPower() {
        UnmodifiableIterator it = this.mLevers.iterator();
        while (it.hasNext()) {
            ((SettingsLever) it.next()).enableLowPower();
        }
    }

    public void disableLowPower() {
        UnmodifiableIterator it = this.mLevers.iterator();
        while (it.hasNext()) {
            ((SettingsLever) it.next()).disableLowPower();
        }
    }

    public static SharedPreferences getSharedPreferences(Context context) {
        return context.createDeviceProtectedStorageContext().getSharedPreferences("original_levers_preferences", 0);
    }
}
