package com.google.android.flipendo.logging;

import android.hardware.google.pixel.vendor.PixelAtoms;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.frameworks.stats.Annotation;
import android.frameworks.stats.AnnotationSet;
import android.frameworks.stats.AnnotationValue;
import android.frameworks.stats.IStats;
import android.frameworks.stats.VendorAtom;
import android.frameworks.stats.VendorAtomValue;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.provider.Settings;
import android.util.Log;
import com.google.android.flipendo.settings.SettingsController;
import com.google.android.flipendo.utils.DeviceConfigUtils;
import java.util.Optional;


public abstract class WestworldLogger {

    public enum FlipendoEnabledType {
        BOOT_COMPLETED,
        NORMAL
    }

    public static void logFlipendoEnabledAtom(boolean z, FlipendoEnabledType flipendoEnabledType) {
        PixelAtoms.FlipendoEnabled.Type flipendoEnabledType;
        PixelAtoms.FlipendoEnabled.State flipendoEnabledState = z ? PixelAtoms.FlipendoEnabled.State.ON : PixelAtoms.FlipendoEnabled.State.OFF;
        int iOrdinal = flipendoEnabledType.ordinal();
        if (iOrdinal == 0) {
            flipendoEnabledType = PixelAtoms.FlipendoEnabled.Type.BOOT_COMPLETED;
        } else if (iOrdinal == 1) {
            flipendoEnabledType = PixelAtoms.FlipendoEnabled.Type.NORMAL;
        } else {
            flipendoEnabledType = PixelAtoms.FlipendoEnabled.Type.UNKNOWN_TYPE;
        }
        reportVendorAtom(createVendorAtomWithValues(100032, createVendorAtomIntValue(flipendoEnabledState.getNumber()), createVendorAtomIntValue(flipendoEnabledType.getNumber())));
    }

    public static void logWorkProfilePreferenceChange(boolean z) {
        reportVendorAtom(createVendorAtomWithValues(100048, createVendorAtomIntValue(z ? 1 : 2)));
    }

    public static void logFlipendoEssentialAppsChange(boolean z, String str, Context context, int i) {
        PixelAtoms.FlipendoEssentialAppsChange.Type flipendoEssentialAppsChangeType;
        try {
            ApplicationInfo applicationInfo = context.getPackageManager().getApplicationInfo(str, 0);
            if (isSideLoaded(applicationInfo, context)) {
                Log.i("WestworldLogger", "Not logging side-loaded app: " + str);
            } else {
                if (z) {
                    flipendoEssentialAppsChangeType = PixelAtoms.FlipendoEssentialAppsChange.Type.WHITELISTED;
                } else {
                    flipendoEssentialAppsChangeType = PixelAtoms.FlipendoEssentialAppsChange.Type.NOT_WHITELISTED;
                }
                VendorAtom vendorAtomCreateVendorAtomWithValues = createVendorAtomWithValues(100033, createVendorAtomIntValue(applicationInfo.uid), createVendorAtomIntValue(flipendoEssentialAppsChangeType.getNumber()), createVendorAtomIntValue(i));
                vendorAtomCreateVendorAtomWithValues.valuesAnnotations = new AnnotationSet[]{createVendorAtomUidAnnotation(0)};
                reportVendorAtom(vendorAtomCreateVendorAtomWithValues);
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.e("WestworldLogger", "Can't find " + str + " package info. Essential app change isn't logged.", e);
        }
    }

    public static void logFlipendoAppUnsuspended(String str, Context context, PixelAtoms.FlipendoAppUnsuspended.Type flipendoAppUnsuspendedType) {
        try {
            ApplicationInfo applicationInfo = context.getPackageManager().getApplicationInfo(str, 0);
            if (isSideLoaded(applicationInfo, context)) {
                Log.i("WestworldLogger", "Not logging side-loaded app: " + str);
            } else {
                VendorAtom vendorAtomCreateVendorAtomWithValues = createVendorAtomWithValues(100035, createVendorAtomIntValue(applicationInfo.uid), createVendorAtomIntValue(DeviceConfigUtils.getResuspendDelayMinutes() * 60), createVendorAtomIntValue(flipendoAppUnsuspendedType.getNumber()));
                vendorAtomCreateVendorAtomWithValues.valuesAnnotations = new AnnotationSet[]{createVendorAtomUidAnnotation(0)};
                reportVendorAtom(vendorAtomCreateVendorAtomWithValues);
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.e("WestworldLogger", "Can't find " + str + " package info. Unsuspension isn't logged.", e);
        }
    }

    public static void logWorkProfileTurnedOff(PixelAtoms.FlipendoWorkProfileTurnedOff.Type flipendoWorkProfileTurnedOffType) {
        reportVendorAtom(createVendorAtomWithValues(100049, createVendorAtomIntValue(flipendoWorkProfileTurnedOffType.getNumber())));
    }

    public static void logFlipendoUIElementAction(PixelAtoms.FlipendoUIElementAction.UIElement flipendoUIElementActionUIElement, PixelAtoms.FlipendoUIElementAction.Action flipendoUIElementActionAction) {
        reportVendorAtom(createVendorAtomWithValues(100041, createVendorAtomIntValue(flipendoUIElementActionUIElement.getNumber()), createVendorAtomIntValue(flipendoUIElementActionAction.getNumber())));
    }

    public static void logFlipendoUpdateTimeElapsed(boolean z, long j) {
        PixelAtoms.FlipendoUpdateTimeElapsed.Type flipendoUpdateTimeElapsedType;
        if (z) {
            flipendoUpdateTimeElapsedType = PixelAtoms.FlipendoUpdateTimeElapsed.Type.ENABLED;
        } else {
            flipendoUpdateTimeElapsedType = PixelAtoms.FlipendoUpdateTimeElapsed.Type.DISABLED;
        }
        reportVendorAtom(createVendorAtomWithValues(100043, createVendorAtomIntValue(flipendoUpdateTimeElapsedType.getNumber()), createVendorAtomLongValue(j)));
    }

    public static void storeFlipendoSavingsMode(Context context, SettingsController.SavingsMode savingsMode) {
        Settings.Secure.putString(context.getContentResolver(), "extra_automatic_power_save_mode", savingsMode.getKeyString(context));
    }

    private static VendorAtomValue createVendorAtomIntValue(int i) {
        VendorAtomValue vendorAtomValue = new VendorAtomValue();
        vendorAtomValue.setIntValue(i);
        return vendorAtomValue;
    }

    private static VendorAtomValue createVendorAtomLongValue(long j) {
        VendorAtomValue vendorAtomValue = new VendorAtomValue();
        vendorAtomValue.setLongValue(j);
        return vendorAtomValue;
    }

    private static VendorAtom createVendorAtomWithValues(int i, VendorAtomValue... vendorAtomValueArr) {
        VendorAtom vendorAtom = new VendorAtom();
        vendorAtom.reverseDomainName = "";
        vendorAtom.atomId = i;
        vendorAtom.values = vendorAtomValueArr;
        return vendorAtom;
    }

    private static AnnotationSet createVendorAtomUidAnnotation(int i) {
        Annotation annotation = new Annotation();
        annotation.annotationId = 1;
        annotation.value = AnnotationValue.boolValue(true);
        AnnotationSet annotationSet = new AnnotationSet();
        annotationSet.valueIndex = i;
        annotationSet.annotations = new Annotation[]{annotation};
        return annotationSet;
    }

    private static void reportVendorAtom(VendorAtom vendorAtom) {
        try {
            Optional optionalTryConnectingToStatsService = tryConnectingToStatsService();
            if (optionalTryConnectingToStatsService.isPresent()) {
                ((IStats) optionalTryConnectingToStatsService.get()).reportVendorAtom(vendorAtom);
            }
        } catch (RemoteException e) {
            Log.e("WestworldLogger", "Failed to log atom to IStats service", e);
        } catch (SecurityException e2) {
            Log.e("WestworldLogger", "Failed to connect to IStats service", e2);
        } catch (Exception e3) {
            Log.e("WestworldLogger", "Failed to log atom to IStats service", e3);
        }
    }

    private static Optional tryConnectingToStatsService() {
        String str = IStats.DESCRIPTOR + "/default";
        if (!ServiceManager.isDeclared(str)) {
            Log.e("WestworldLogger", "IStats is not registered");
            return Optional.empty();
        }
        return Optional.ofNullable(IStats.Stub.asInterface(ServiceManager.waitForDeclaredService(str)));
    }

    private static boolean isSideLoaded(ApplicationInfo applicationInfo, Context context) {
        if ((applicationInfo.flags & 1) != 0) {
            return false;
        }
        try {
            return !"com.android.vending".equals(context.getPackageManager().getInstallerPackageName(applicationInfo.packageName));
        } catch (IllegalArgumentException unused) {
            return false;
        }
    }
}
