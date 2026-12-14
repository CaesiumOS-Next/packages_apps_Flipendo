package com.google.android.flipendo.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.google.android.flipendo.BatterySaverManager;
import com.google.android.flipendo.R;
import com.google.android.flipendo.backup.BackupManagerWrapper;
import com.google.android.flipendo.receiver.BootCompletedBroadcastReceiver$$ExternalSyntheticLambda0;
import com.google.android.flipendo.utils.DeviceConfigUtils;


public final class SettingsController {
    private static SettingsController sSingleton;
    private final String mAggressiveKey;
    private final String mAskKey;
    private final Context mContext;
    private final String mMildKey;
    private final SharedPreferences mSharedPreferences;
    private final String mTerminatorEnabledKey;
    private final String mTerminatorRequestKey;
    private final String mWorkProfileKey;

    public static synchronized SettingsController getInstance(Context context) {
        try {
            if (sSingleton == null) {
                sSingleton = new SettingsController(context.getApplicationContext());
            }
        } catch (Throwable th) {
            throw th;
        }
        return sSingleton;
    }

    private SettingsController(Context context) {
        this.mContext = context.getApplicationContext();
        this.mAggressiveKey = SavingsMode.AGGRESSIVE.getKeyString(context);
        this.mMildKey = SavingsMode.MILD.getKeyString(context);
        this.mAskKey = SavingsMode.ASK.getKeyString(context);
        this.mWorkProfileKey = context.getString(R.string.work_profile_key);
        this.mTerminatorRequestKey = context.getString(R.string.terminator_request_key);
        this.mTerminatorEnabledKey = context.getString(R.string.terminator_enabled_key);
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        this.mSharedPreferences = sharedPreferences;
        sharedPreferences.registerOnSharedPreferenceChangeListener(new SharedPreferences.OnSharedPreferenceChangeListener() { // from class: com.google.android.flipendo.settings.SettingsController$$ExternalSyntheticLambda0
            @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
            public final void onSharedPreferenceChanged(SharedPreferences sharedPreferences2, String str) {
                this.f$0.lambda$new$0(sharedPreferences2, str);
            }
        });
    }


    public /* synthetic */ void lambda$new$0(SharedPreferences sharedPreferences, String str) {
        BackupManagerWrapper.getInstance(this.mContext).dataChanged();
    }

    public SavingsMode getSavedSavingsMode() {
        if (!isSavingsModeSetByTheUser()) {
            return DeviceConfigUtils.getDefaultSavingsMode();
        }
        if (this.mSharedPreferences.getBoolean(this.mAskKey, false)) {
            if (!DeviceConfigUtils.getIsAskEveryTimeFeatureEnabled()) {
                Log.w("SettingsController", "User selected `ask`, but feature is disabled");
                return SavingsMode.MILD;
            }
            return SavingsMode.ASK;
        }
        if (this.mSharedPreferences.getBoolean(this.mAggressiveKey, false)) {
            return SavingsMode.AGGRESSIVE;
        }
        if (!this.mSharedPreferences.getBoolean(this.mMildKey, false)) {
            Log.w("SettingsController", "At least one key is set, but none are true. Assuming mild.");
        }
        return SavingsMode.MILD;
    }

    public boolean isSavingsModeSetByTheUser() {
        return this.mSharedPreferences.contains(this.mAggressiveKey) || this.mSharedPreferences.contains(this.mMildKey) || this.mSharedPreferences.contains(this.mAskKey);
    }

    public boolean shouldIgnoreWorkProfile() {
        return this.mSharedPreferences.getBoolean(this.mWorkProfileKey, false);
    }

    public boolean shouldExecuteTerminator() {
        return this.mSharedPreferences.getBoolean(this.mTerminatorRequestKey, false);
    }

    public void setEnableTerminatorRequest(boolean z) {
        this.mSharedPreferences.edit().putBoolean(this.mTerminatorRequestKey, z).apply();
    }

    public boolean isTerminatorModeEnabled() {
        return this.mSharedPreferences.getBoolean(this.mTerminatorEnabledKey, false);
    }

    public void setTerminatorModeEnabled(boolean z) {
        this.mSharedPreferences.edit().putBoolean(this.mTerminatorEnabledKey, z).apply();
    }

    public void clearTerminatorModeStorage() {
        this.mSharedPreferences.edit().remove(this.mTerminatorRequestKey).remove(this.mTerminatorEnabledKey).apply();
    }

    public void setSavingsMode(SavingsMode savingsMode) {
        SharedPreferences.Editor editorEdit = this.mSharedPreferences.edit();
        SavingsMode savingsMode2 = SavingsMode.MILD;
        SharedPreferences.Editor editorPutBoolean = editorEdit.putBoolean(savingsMode2.getKeyString(this.mContext), savingsMode.equals(savingsMode2));
        SavingsMode savingsMode3 = SavingsMode.AGGRESSIVE;
        SharedPreferences.Editor editorPutBoolean2 = editorPutBoolean.putBoolean(savingsMode3.getKeyString(this.mContext), savingsMode.equals(savingsMode3));
        SavingsMode savingsMode4 = SavingsMode.ASK;
        editorPutBoolean2.putBoolean(savingsMode4.getKeyString(this.mContext), savingsMode.equals(savingsMode4)).apply();
        if (savingsMode.equals(savingsMode4)) {
            BatterySaverManager.getInstance(this.mContext).ifPresent(new BootCompletedBroadcastReceiver$$ExternalSyntheticLambda0());
        }
    }

    String getModeTitle() {
        return getSavedSavingsMode().getModeTitle(this.mContext);
    }

    public enum SavingsMode {
        MILD(R.string.savings_mode_mild_key, R.string.savings_mode_mild_title),
        AGGRESSIVE(R.string.savings_mode_aggressive_key, R.string.savings_mode_aggressive_title),
        ASK(R.string.savings_mode_ask_key, R.string.savings_mode_ask_title);

        private final int mKey;
        private final int mTitleId;

        SavingsMode(int i, int i2) {
            this.mKey = i;
            this.mTitleId = i2;
        }

        public String getKeyString(Context context) {
            return context.getString(this.mKey);
        }

        public String getModeTitle(Context context) {
            return context.getString(this.mTitleId);
        }
    }

    public static SharedPreferences getSharedPreferences(Context context) {
        return context.createDeviceProtectedStorageContext().getSharedPreferences("settings_preferences", 0);
    }
}
