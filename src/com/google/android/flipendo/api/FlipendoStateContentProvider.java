package com.google.android.flipendo.api;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.PowerManager;
import android.util.Log;
import com.android.settingslib.fuelgauge.BatterySaverUtils;
import com.google.android.flipendo.BatterySaverManager;
import com.google.android.flipendo.InternalStateController;
import com.google.android.flipendo.settings.SettingsController;
import com.google.common.collect.ImmutableSet;
import java.security.AccessControlException;
import java.util.Set;
import java.util.function.Consumer;


public class FlipendoStateContentProvider extends ContentProvider {
    private static final Set AVAILABLE_METHODS = ImmutableSet.of((Object) "get_flipendo_state", (Object) "force_enable_flipendo_method", (Object) "update_flipendo_mode_method", (Object) "update_terminator_mode_method");
    private static final String TAG = "FlipendoStateCP";

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        return true;
    }

    @Override // android.content.ContentProvider
    public Bundle call(String str, String str2, Bundle bundle) {
        if (!AVAILABLE_METHODS.contains(str)) {
            throw new UnsupportedOperationException("Unsupported method: " + str);
        }
        String callingPackageNonFinal = getCallingPackageNonFinal();
        if (callingPackageNonFinal == null || !ApiCallingPackageVerifier.isAllowedToUseApi(getContext(), callingPackageNonFinal)) {
            throw new AccessControlException("Calling package is null or not allowed: " + callingPackageNonFinal);
        }
        StringBuilder sb = new StringBuilder("Responded to ");
        sb.append(str);
        sb.append(" with bundle: ");
        sb.append(bundle == null ? "null" : bundle);
        Log.v(TAG, sb.toString());
        if ("update_terminator_mode_method".equals(str)) {
            if (isValidTerminatorModeRequest(bundle)) {
                return bundle.getBoolean("enable_terminator", false) ? enableTerminatorMode() : disableTerminatorMode();
            }
            Log.w(TAG, "Invalid update terminator mode extras");
        } else {
            if ("force_enable_flipendo_method".equals(str)) {
                return forceEnableFlipendo();
            }
            if ("update_flipendo_mode_method".equals(str)) {
                return updateFlipendoMode(bundle);
            }
            if ("get_flipendo_state".equals(str)) {
                return getFlipendoState();
            }
        }
        return Bundle.EMPTY;
    }

    @Override // android.content.ContentProvider
    public Cursor query(Uri uri, String[] strArr, String str, String[] strArr2, String str2) {
        throw new UnsupportedOperationException();
    }

    @Override // android.content.ContentProvider
    public String getType(Uri uri) {
        throw new UnsupportedOperationException();
    }

    @Override // android.content.ContentProvider
    public Uri insert(Uri uri, ContentValues contentValues) {
        throw new UnsupportedOperationException();
    }

    @Override // android.content.ContentProvider
    public int delete(Uri uri, String str, String[] strArr) {
        throw new UnsupportedOperationException();
    }

    @Override // android.content.ContentProvider
    public int update(Uri uri, ContentValues contentValues, String str, String[] strArr) {
        throw new UnsupportedOperationException();
    }

    private Bundle forceEnableFlipendo() {
        Context context = getContext();
        if (!BatterySaverManager.getInstance(context).isPresent()) {
            return Bundle.EMPTY;
        }
        BatterySaverManager batterySaverManager = (BatterySaverManager) BatterySaverManager.getInstance(context).get();
        batterySaverManager.setForceEnableFlipendo(true);
        boolean zIsPowerSaveMode = ((PowerManager) context.getSystemService(PowerManager.class)).isPowerSaveMode();
        Log.d(TAG, "Force enable Flipendo, is power save mode: " + zIsPowerSaveMode);
        if (zIsPowerSaveMode) {
            batterySaverManager.updateState(TAG);
        } else {
            BatterySaverUtils.setPowerSaveMode(context, true, false, 6);
        }
        return Bundle.EMPTY;
    }

    private Bundle enableTerminatorMode() {
        Context context = getContext();
        if (!BatterySaverManager.getInstance(context).isPresent()) {
            return Bundle.EMPTY;
        }
        BatterySaverManager batterySaverManager = (BatterySaverManager) BatterySaverManager.getInstance(context).get();
        batterySaverManager.setForceEnableFlipendo(true);
        SettingsController settingsController = SettingsController.getInstance(context);
        if (!settingsController.isTerminatorModeEnabled()) {
            settingsController.setEnableTerminatorRequest(true);
        }
        batterySaverManager.updateState(TAG);
        return Bundle.EMPTY;
    }

    private Bundle disableTerminatorMode() {
        Context context = getContext();
        if (!BatterySaverManager.getInstance(context).isPresent()) {
            return Bundle.EMPTY;
        }
        SettingsController settingsController = SettingsController.getInstance(context);
        settingsController.setEnableTerminatorRequest(false);
        settingsController.setTerminatorModeEnabled(false);
        BatterySaverManager batterySaverManager = (BatterySaverManager) BatterySaverManager.getInstance(context).get();
        batterySaverManager.setForceEnableFlipendo(false);
        if (settingsController.getSavedSavingsMode().equals(SettingsController.SavingsMode.AGGRESSIVE) && ((PowerManager) context.getSystemService(PowerManager.class)).isPowerSaveMode()) {
            batterySaverManager.recoverFlipendo(TAG);
        } else {
            batterySaverManager.updateState(TAG);
        }
        return Bundle.EMPTY;
    }

    private Bundle updateFlipendoMode(Bundle bundle) {
        if (bundle != null) {
            final int i = bundle.getInt("update_flipendo_mode", 0);
            BatterySaverManager.getInstance(getContext()).ifPresent(new Consumer() { // from class: com.google.android.flipendo.api.FlipendoStateContentProvider$$ExternalSyntheticLambda0
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    ((BatterySaverManager) obj).updateFlipendoMode(i);
                }
            });
        }
        return Bundle.EMPTY;
    }

    private Bundle getFlipendoState() {
        Bundle bundle = new Bundle(2);
        bundle.putBoolean("flipendo_state", InternalStateController.getInstance(getContext()).isFlipendoEnabled());
        bundle.putBoolean("is_flipendo_aggressive", SettingsController.getInstance(getContext()).getSavedSavingsMode() == SettingsController.SavingsMode.AGGRESSIVE);
        return bundle;
    }

    private static boolean isValidTerminatorModeRequest(Bundle bundle) {
        return (bundle == null || bundle.isEmpty() || !bundle.containsKey("enable_terminator")) ? false : true;
    }

    String getCallingPackageNonFinal() {
        return getCallingPackage();
    }
}
