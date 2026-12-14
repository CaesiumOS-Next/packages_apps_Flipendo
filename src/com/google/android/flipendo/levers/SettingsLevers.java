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
        Predicate predicateBooleanSupplierToPredicate = SettingsLever.booleanSupplierToPredicate(new BooleanSupplier() { // from class: com.google.android.flipendo.levers.SettingsLevers$$ExternalSyntheticLambda0
            @Override // java.util.function.BooleanSupplier
            public final boolean getAsBoolean() {
                return DeviceConfigUtils.getDisableBleScanningLeverEnabled();
            }
        });
        Supplier supplier = new Supplier() { // from class: com.google.android.flipendo.levers.SettingsLevers$$ExternalSyntheticLambda1
            @Override // java.util.function.Supplier
            public final Object get() {
                return SettingsLevers.m220$r8$lambda$cD8LSDcwXk4o3qobDXGuhTKUW4();
            }
        };
        SettingsLever.Namespace namespace = SettingsLever.Namespace.GLOBAL;
        SettingsLever.OriginalLocation originalLocation = SettingsLever.OriginalLocation.FLIPENDO_SETTINGS;
        this.mLevers = ImmutableList.of((Object) new SettingsLever(context, "ble_scan_always_enabled", predicateBooleanSupplierToPredicate, supplier, namespace, originalLocation, sharedPreferences), (Object) new SettingsLever(context, "wifi_scan_always_enabled", SettingsLever.booleanSupplierToPredicate(new BooleanSupplier() { // from class: com.google.android.flipendo.levers.SettingsLevers$$ExternalSyntheticLambda2
            @Override // java.util.function.BooleanSupplier
            public final boolean getAsBoolean() {
                return DeviceConfigUtils.getDisableWifiScanningLeverEnabled();
            }
        }), new Supplier() { // from class: com.google.android.flipendo.levers.SettingsLevers$$ExternalSyntheticLambda3
            @Override // java.util.function.Supplier
            public final Object get() {
                return SettingsLevers.m221$r8$lambda$ozzU6j1yzOJFrIO4WUgAWgkgPY();
            }
        }, namespace, originalLocation, sharedPreferences), (Object) new SettingsLever(context, "screen_off_timeout", SettingsLever.booleanSupplierToPredicate(new BooleanSupplier() { // from class: com.google.android.flipendo.levers.SettingsLevers$$ExternalSyntheticLambda4
            @Override // java.util.function.BooleanSupplier
            public final boolean getAsBoolean() {
                return DeviceConfigUtils.getReduceScreenOffTimeoutEnabled();
            }
        }).and(SettingsLever.checkGreaterThanPredicate(new Supplier() { // from class: com.google.android.flipendo.levers.SettingsLevers$$ExternalSyntheticLambda5
            @Override // java.util.function.Supplier
            public final Object get() {
                return DeviceConfigUtils.getScreenOffTimeoutMillis();
            }
        })), new Supplier() { // from class: com.google.android.flipendo.levers.SettingsLevers$$ExternalSyntheticLambda5
            @Override // java.util.function.Supplier
            public final Object get() {
                return DeviceConfigUtils.getScreenOffTimeoutMillis();
            }
        }, SettingsLever.Namespace.SYSTEM, SettingsLever.OriginalLocation.DEVICE_SETTINGS, sharedPreferences));
    }

    public static /* synthetic */ String m220$r8$lambda$cD8LSDcwXk4o3qobDXGuhTKUW4() {
        return "0";
    }

    public static /* synthetic */ String m221$r8$lambda$ozzU6j1yzOJFrIO4WUgAWgkgPY() {
        return "0";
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
