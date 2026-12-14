package com.google.android.flipendo;

import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.util.Log;
import com.google.android.flipendo.utils.ThreadUtils;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Optional;


public final class InternalStateController {
    static final String INTERNAL_STATE_FILE_NAME = "internal_state";
    static final String RESUSPEND_STATE_FILE_NAME = "resuspend_state";
    static final String RESUSPEND_TIMESTAMPS_FILE_NAME = "resuspend_timestamps";
    private static InternalStateController sSingleton;
    private final Context mContext;
    private final SharedPreferences mInternalStateSharedPreferences;
    private final String mKeyPrefixResuspendWarningPosted;
    private final String mKeyPromoShownCount;
    private final String mKeyState;
    private final String mKeyWorkProfile;
    private final String mKeyWorkProfilePauseTimestamp;
    private final String mKeyWorkProfileWarningPosted;
    private final SharedPreferences mResuspendStateSharedPreferences;
    private final SharedPreferences mResuspendTimestampsSharedPreferences;

    public static synchronized InternalStateController getInstance(Context context) {
        try {
            if (sSingleton == null) {
                sSingleton = new InternalStateController(context.getApplicationContext());
            }
        } catch (Throwable th) {
            throw th;
        }
        return sSingleton;
    }

    private InternalStateController(Context context) {
        this.mContext = context.getApplicationContext();
        this.mInternalStateSharedPreferences = context.createDeviceProtectedStorageContext().getSharedPreferences(INTERNAL_STATE_FILE_NAME, 0);
        this.mResuspendTimestampsSharedPreferences = context.createDeviceProtectedStorageContext().getSharedPreferences(RESUSPEND_TIMESTAMPS_FILE_NAME, 0);
        this.mResuspendStateSharedPreferences = context.createDeviceProtectedStorageContext().getSharedPreferences(RESUSPEND_STATE_FILE_NAME, 0);
        this.mKeyState = context.getString(R.string.shared_pref_internal_state_state_key);
        this.mKeyPromoShownCount = context.getString(R.string.shared_pref_internal_state_promo_count_key);
        this.mKeyWorkProfile = context.getString(R.string.shared_pref_lever_work_profile_key);
        this.mKeyPrefixResuspendWarningPosted = context.getString(R.string.shared_pref_resuspend_state_resuspend_warning_posted_key_prefix);
        this.mKeyWorkProfilePauseTimestamp = context.getString(R.string.shared_pref_resuspend_state_work_profile_pause_timestamp_key);
        this.mKeyWorkProfileWarningPosted = context.getString(R.string.shared_pref_resuspend_state_work_profile_warning_posted_key);
    }

    public void setState(InternalState internalState) {
        if (ThreadUtils.isMainThread()) {
            Log.w("InternalStateController", "setState called from main thread");
        }
        SharedPreferences.Editor editorEdit = this.mInternalStateSharedPreferences.edit();
        editorEdit.putInt(this.mKeyState, internalState.getNumber());
        Preconditions.checkArgument(editorEdit.commit(), "Failed to write our internal state %s", internalState.name());
        if (Settings.Secure.putInt(this.mContext.getContentResolver(), "backup_skip_user_facing_data", internalState == InternalState.ENABLED ? 1 : 0)) {
            return;
        }
        Log.e("InternalStateController", "Failed to write backup secure setting");
    }

    public void clearForTest() {
        this.mInternalStateSharedPreferences.edit().clear().commit();
        this.mResuspendStateSharedPreferences.edit().clear().commit();
        this.mResuspendTimestampsSharedPreferences.edit().clear().commit();
    }

    abstract /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$google$android$flipendo$InternalState;

        static {
            int[] iArr = new int[InternalState.values().length];
            $SwitchMap$com$google$android$flipendo$InternalState = iArr;
            try {
                iArr[InternalState.UNKNOWN.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$google$android$flipendo$InternalState[InternalState.DISABLED.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$google$android$flipendo$InternalState[InternalState.ENABLED.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    public boolean isFlipendoEnabled() {
        InternalState state = getState();
        int i = AnonymousClass1.$SwitchMap$com$google$android$flipendo$InternalState[state.ordinal()];
        if (i == 1 || i == 2) {
            return false;
        }
        if (i == 3) {
            return true;
        }
        throw new AssertionError("Unexpected state: " + state);
    }

    public boolean shouldTurnWorkProfileBackOn() {
        boolean z = this.mInternalStateSharedPreferences.getBoolean(this.mKeyWorkProfile, false);
        Log.i("InternalStateController", "shouldTurnWorkProfileBackOn? " + z);
        return z;
    }

    public void setTurnedOffWorkProfile(boolean z) {
        Log.i("InternalStateController", "Recording disabled work profile " + z);
        this.mInternalStateSharedPreferences.edit().putBoolean(this.mKeyWorkProfile, z).apply();
    }

    public InternalState getState() {
        return InternalState.forNumber(this.mInternalStateSharedPreferences.getInt(this.mKeyState, InternalState.UNKNOWN.getNumber()));
    }

    public ImmutableMap getAllResuspendTimestamps() {
        return ImmutableMap.copyOf((Map) this.mResuspendTimestampsSharedPreferences.getAll());
    }

    public Optional getResuspendTimestamp(String str) {
        if (!this.mResuspendTimestampsSharedPreferences.contains(str)) {
            return Optional.empty();
        }
        return Optional.of(Long.valueOf(this.mResuspendTimestampsSharedPreferences.getLong(str, 0L)));
    }

    public void setResuspendTimestamp(String str, long j) {
        this.mResuspendTimestampsSharedPreferences.edit().putLong(str, j).apply();
    }

    public boolean hasResuspendWarningNotificationPosted(String str) {
        return this.mResuspendStateSharedPreferences.getBoolean(getResuspendWarningKey(str), false);
    }

    public void setResuspendWarningNotificationPosted(String str) {
        this.mResuspendStateSharedPreferences.edit().putBoolean(getResuspendWarningKey(str), true).apply();
    }

    private void clearResuspendWarningNotificationPosted(String str) {
        this.mResuspendStateSharedPreferences.edit().remove(getResuspendWarningKey(str)).apply();
    }

    public void clearResuspendState(String str) {
        removeResuspendTimestamp(str);
        clearResuspendWarningNotificationPosted(str);
    }

    public void clearWorkProfileState() {
        clearWorkProfilePauseTimestamp();
        clearWorkProfileWarningPosted();
    }

    public Optional getWorkProfilePauseTimestamp() {
        if (!this.mResuspendStateSharedPreferences.contains(this.mKeyWorkProfilePauseTimestamp)) {
            return Optional.empty();
        }
        return Optional.of(Long.valueOf(this.mResuspendStateSharedPreferences.getLong(this.mKeyWorkProfilePauseTimestamp, 0L)));
    }

    public void setWorkProfileWarningPosted() {
        this.mResuspendStateSharedPreferences.edit().putBoolean(this.mKeyWorkProfileWarningPosted, true).apply();
    }

    public boolean hasWorkProfileWarningPosted() {
        return this.mResuspendStateSharedPreferences.getBoolean(this.mKeyWorkProfileWarningPosted, false);
    }

    public void clearAllResuspensionStorage() {
        Log.i("InternalStateController", "Clearing all resuspension storage");
        this.mResuspendStateSharedPreferences.edit().clear().apply();
        this.mResuspendTimestampsSharedPreferences.edit().clear().apply();
    }

    private void removeResuspendTimestamp(String str) {
        this.mResuspendTimestampsSharedPreferences.edit().remove(str).apply();
    }

    private String getResuspendWarningKey(String str) {
        return this.mKeyPrefixResuspendWarningPosted + str;
    }

    private void clearWorkProfilePauseTimestamp() {
        this.mResuspendStateSharedPreferences.edit().remove(this.mKeyWorkProfilePauseTimestamp).apply();
    }

    private void clearWorkProfileWarningPosted() {
        this.mResuspendStateSharedPreferences.edit().remove(this.mKeyWorkProfileWarningPosted).apply();
    }
}
