package com.google.android.flipendo.levers;

import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.ContentObserver;
import android.net.Uri;
import android.provider.Settings;
import android.util.Log;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;


final class SettingsLever {
    static final String ORIGINAL_SUFFIX = "_original";
    private final ContentResolver mContentResolver;
    private final Supplier mLowPowerStateSupplier;
    private final Namespace mNamespace;
    private final OriginalLocation mOriginalSettingLocation;
    private final String mSetting;
    ContentObserver mSettingModificationObserver = null;
    private final SharedPreferences mSharedPreferences;
    private final Predicate mShouldEnableLever;

    enum Namespace {
        GLOBAL,
        SECURE,
        SYSTEM
    }

    enum OriginalLocation {
        DEVICE_SETTINGS,
        FLIPENDO_SETTINGS
    }

    SettingsLever(Context context, String str, Predicate predicate, Supplier supplier, Namespace namespace, OriginalLocation originalLocation, SharedPreferences sharedPreferences) {
        this.mContentResolver = context.getContentResolver();
        this.mSetting = str;
        this.mShouldEnableLever = predicate;
        this.mLowPowerStateSupplier = supplier;
        this.mNamespace = namespace;
        this.mOriginalSettingLocation = originalLocation;
        this.mSharedPreferences = sharedPreferences;
    }

    void enableLowPower() {
        if (this.mNamespace == Namespace.SYSTEM && !Settings.System.PUBLIC_SETTINGS.contains(this.mSetting)) {
            Log.e("SettingsLever", String.format("Lever %s is not writable, skipping.", this.mSetting));
            return;
        }
        String settingValue = getSettingValue();
        if (settingValue == null) {
            Log.w("SettingsLever", String.format("Current settings for lever %s is null; skipping", this.mSetting));
            return;
        }
        if (!this.mShouldEnableLever.test(settingValue)) {
            Log.v("SettingsLever", String.format("ShouldEnableLever is false for setting %s; skipping", this.mSetting));
            return;
        }
        Uri settingUri = getSettingUri();
        final String str = (String) this.mLowPowerStateSupplier.get();
        Log.v("SettingsLever", String.format("Updating lever %s to %s", this.mSetting, str));
        putSettingValue(str);
        putSettingOriginalValue(settingValue);
        ContentObserver contentObserver = new ContentObserver(null) { // from class: com.google.android.flipendo.levers.SettingsLever.1
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                super.onChange(z);
                if (z) {
                    return;
                }
                String settingValue2 = SettingsLever.this.getSettingValue();
                if (settingValue2.equals(str)) {
                    Log.v("SettingsLever", "New value from user matches low power state. Skipping");
                    return;
                }
                Log.v("SettingsLever", String.format("User changed value for lever %s to %s", SettingsLever.this.mSetting, settingValue2));
                SettingsLever.this.mContentResolver.unregisterContentObserver(SettingsLever.this.mSettingModificationObserver);
                SettingsLever.this.putSettingOriginalValue(null);
            }
        };
        this.mSettingModificationObserver = contentObserver;
        this.mContentResolver.registerContentObserver(settingUri, false, contentObserver);
    }

    void disableLowPower() {
        String settingOriginalValue = getSettingOriginalValue();
        if (settingOriginalValue == null) {
            Log.v("SettingsLever", String.format("Original value for lever %s is null; skipping restore", this.mSetting));
            return;
        }
        ContentObserver contentObserver = this.mSettingModificationObserver;
        if (contentObserver != null) {
            this.mContentResolver.unregisterContentObserver(contentObserver);
            this.mSettingModificationObserver = null;
        }
        boolean zEquals = ((String) this.mLowPowerStateSupplier.get()).equals(getSettingValue());
        String str = this.mSetting;
        if (zEquals) {
            Log.v("SettingsLever", String.format("Restoring lever %s to %s", str, settingOriginalValue));
            putSettingValue(settingOriginalValue);
            putSettingOriginalValue(null);
            return;
        }
        Log.v("SettingsLever", String.format("User has changed lever %s without ContentObserver firing; skipping restore.", str));
    }


    public String getSettingValue() {
        int iOrdinal = this.mNamespace.ordinal();
        if (iOrdinal == 0) {
            return Settings.Global.getString(this.mContentResolver, this.mSetting);
        }
        if (iOrdinal == 1) {
            return Settings.Secure.getString(this.mContentResolver, this.mSetting);
        }
        if (iOrdinal == 2) {
            return Settings.System.getString(this.mContentResolver, this.mSetting);
        }
        throw new RuntimeException("Invalid namespace");
    }

    private String getSettingOriginalValue() {
        String str = this.mSetting + ORIGINAL_SUFFIX;
        int iOrdinal = this.mOriginalSettingLocation.ordinal();
        if (iOrdinal != 0) {
            if (iOrdinal == 1) {
                return this.mSharedPreferences.getString(str, null);
            }
            throw new RuntimeException("Invalid original setting location");
        }
        int iOrdinal2 = this.mNamespace.ordinal();
        if (iOrdinal2 == 0) {
            return Settings.Global.getString(this.mContentResolver, str);
        }
        if (iOrdinal2 == 1) {
            return Settings.Secure.getString(this.mContentResolver, str);
        }
        if (iOrdinal2 == 2) {
            return Settings.Secure.getString(this.mContentResolver, str);
        }
        throw new RuntimeException("Invalid namespace");
    }

    private Uri getSettingUri() {
        int iOrdinal = this.mNamespace.ordinal();
        if (iOrdinal == 0) {
            return Settings.Global.getUriFor(this.mSetting);
        }
        if (iOrdinal == 1) {
            return Settings.Secure.getUriFor(this.mSetting);
        }
        if (iOrdinal == 2) {
            return Settings.System.getUriFor(this.mSetting);
        }
        throw new RuntimeException("Invalid namespace");
    }

    private void putSettingValue(String str) {
        int iOrdinal = this.mNamespace.ordinal();
        if (iOrdinal == 0) {
            Settings.Global.putString(this.mContentResolver, this.mSetting, str);
        } else if (iOrdinal == 1) {
            Settings.Secure.putString(this.mContentResolver, this.mSetting, str);
        } else {
            if (iOrdinal != 2) {
                return;
            }
            Settings.System.putString(this.mContentResolver, this.mSetting, str);
        }
    }


    public void putSettingOriginalValue(String str) {
        String str2 = this.mSetting + ORIGINAL_SUFFIX;
        int iOrdinal = this.mOriginalSettingLocation.ordinal();
        if (iOrdinal != 0) {
            if (iOrdinal == 1) {
                this.mSharedPreferences.edit().putString(str2, str).apply();
                return;
            }
            throw new RuntimeException("Invalid original setting location");
        }
        int iOrdinal2 = this.mNamespace.ordinal();
        if (iOrdinal2 == 0) {
            Settings.Global.putString(this.mContentResolver, str2, str);
        } else if (iOrdinal2 == 1) {
            Settings.Secure.putString(this.mContentResolver, str2, str);
        } else {
            if (iOrdinal2 == 2) {
                Settings.Secure.putString(this.mContentResolver, str2, str);
                return;
            }
            throw new RuntimeException("Invalid namespace");
        }
    }

    static Predicate booleanSupplierToPredicate(final BooleanSupplier booleanSupplier) {
        return new Predicate() { // from class: com.google.android.flipendo.levers.SettingsLever$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return booleanSupplier.getAsBoolean();
            }
        };
    }

    static Predicate checkGreaterThanPredicate(final Supplier supplier) {
        return new Predicate() { // from class: com.google.android.flipendo.levers.SettingsLever$$ExternalSyntheticLambda1
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return SettingsLever.$r8$lambda$0uxWr2xDSlLSnqUwZrjYE4Iyw8c(supplier, (String) obj);
            }
        };
    }

    public static /* synthetic */ boolean $r8$lambda$0uxWr2xDSlLSnqUwZrjYE4Iyw8c(Supplier supplier, String str) {
        return Integer.parseInt(str) > Integer.parseInt((String) supplier.get());
    }
}
