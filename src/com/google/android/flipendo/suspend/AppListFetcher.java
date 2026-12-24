package com.google.android.flipendo.suspend;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.SystemClock;
import android.util.ArraySet;
import android.util.Log;
import com.android.settingslib.fuelgauge.BatteryUtils;
import com.google.android.flipendo.collectors.ImmutableCollectors;
import com.google.android.flipendo.utils.AllowedAppsUtils;
import com.google.android.flipendo.utils.DeviceConfigUtils;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class AppListFetcher {
    private static AppListFetcher sInstance;
    private final AllowedAppListManager mAllowedAppListManager;
    private final Context mContext;
    private final PackageManager mPackageManager;
    private final ImmutableList mPackagesToSkip;
    private final ImmutableList mTerminatorModePackagesToSkip;

    public static synchronized AppListFetcher getInstance(Context context) {
        AppListFetcher appListFetcher;
        try {
            appListFetcher = sInstance;
            if (appListFetcher == null) {
                appListFetcher = new AppListFetcher(context);
            }
            sInstance = appListFetcher;
        } catch (Throwable th) {
            throw th;
        }
        return appListFetcher;
    }

    private AppListFetcher(Context context) {
        this.mContext = context.getApplicationContext();
        PackageManager packageManager = context.getPackageManager();
        this.mPackageManager = packageManager;
        this.mAllowedAppListManager = AllowedAppListManager.getInstance(context);
        this.mPackagesToSkip = ImmutableList.builder().add((Object[]) new String[]{"com.google.android.apps.betterbug", "com.google.android.GoogleCamera", "com.google.android.deskclock", "com.google.android.apps.messaging", "com.google.android.dialer", "com.android.vending", "com.google.android.apps.safetyhub", "com.android.settings", "com.google.android.euicc", "com.google.android.flipendo", "com.google.android.apps.wellbeing"}).add((Object) getDefaultLauncherPackageName(packageManager)).addAll((Iterable) DeviceConfigUtils.getAdditionalEssentialApps()).build();
        this.mTerminatorModePackagesToSkip = ImmutableList.builder().add((Object[]) new String[]{"com.google.android.flipendo", "com.google.android.dialer", "com.android.settings", "com.google.android.apps.turbo"}).add((Object) getDefaultLauncherPackageName(packageManager)).build();
    }

    private List getInstalledApplications(Context context) {
        return context.getPackageManager().getInstalledApplications(269221888);
    }

    ImmutableSet getAllPackagesToSuspend() {
        final ArraySet a11yPackageNames = BatteryUtils.getA11yPackageNames(this.mContext);
        Log.d("AppListFetcher", "accessibilityPackages: " + a11yPackageNames);
        return (ImmutableSet) getInstalledApplications(this.mContext).stream().filter(obj -> !isSystemAppWithoutLauncherIntent((ApplicationInfo) obj, this.mPackageManager)).map(objValue -> ((ApplicationInfo) objValue).packageName).filter(obj -> shouldSuspendPackage((String) obj)).filter(objValue -> !a11yPackageNames.contains((String) objValue)).collect(ImmutableCollectors.toImmutableSet());
    }

    ImmutableSet getTerminatorModePackagesToSuspend() {
        final ArraySet a11yPackageNames = BatteryUtils.getA11yPackageNames(this.mContext);
        return (ImmutableSet) getInstalledApplications(this.mContext).stream().filter(obj -> !isSystemAppWithoutLauncherIntent((ApplicationInfo) obj, this.mPackageManager)).map(objValue -> ((ApplicationInfo) objValue).packageName).filter(objValue -> !this.mTerminatorModePackagesToSkip.contains((String) objValue)).filter(objValue -> !a11yPackageNames.contains((String) objValue)).collect(ImmutableCollectors.toImmutableSet());
    }

    ArraySet getAllPackagesToSuspendForWork() {
        final int workProfileUserId = AllowedAppsUtils.getWorkProfileUserId(this.mContext);
        if (workProfileUserId == -10000) {
            return new ArraySet();
        }
        Context contextAsUser = AllowedAppsUtils.getContextAsUser(this.mContext, workProfileUserId);
        final PackageManager packageManager = contextAsUser.getPackageManager();
        return (ArraySet) getInstalledApplications(contextAsUser).stream().filter(obj -> !isSystemAppWithoutLauncherIntent((ApplicationInfo) obj, packageManager)).map(objValue -> AppListFetcher.getKey(workProfileUserId, ((ApplicationInfo) objValue).packageName)).filter(obj -> shouldSuspendPackage((String) obj)).map(objValue -> AllowedAppsUtils.getPackageName((String) objValue)).collect(Collectors.toCollection(() -> new ArraySet()));
    }

    public ImmutableList getRequiredAppsList() {
        return this.mPackagesToSkip;
    }

    boolean shouldSuspendPackage(String str) {
        return (this.mPackagesToSkip.contains(str) || this.mAllowedAppListManager.isPackageAllowed(str)) ? false : true;
    }

    public String[] identifyUnsuspendablePackages(String[] strArr) {
        Locale locale = Locale.ROOT;
        Log.d("AppListFetcher", String.format(locale, "Calling PackageManager#getUnsuspendablePackages with %d apps", Integer.valueOf(strArr.length)));
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        String[] unsuspendablePackages = this.mPackageManager.getUnsuspendablePackages(strArr);
        Log.d("AppListFetcher", String.format(locale, "Completed getUnsuspendablePackages in %d ms", Long.valueOf(SystemClock.elapsedRealtime() - jElapsedRealtime)));
        return unsuspendablePackages;
    }

    public static String getKey(int i, String str) {
        return i + "|" + str;
    }

    private static String getDefaultLauncherPackageName(PackageManager packageManager) {
        ActivityInfo activityInfo;
        ResolveInfo resolveInfoResolveActivity = packageManager.resolveActivity(new Intent("android.intent.action.MAIN").addCategory("android.intent.category.HOME"), 65536);
        return (resolveInfoResolveActivity == null || (activityInfo = resolveInfoResolveActivity.activityInfo) == null) ? "" : activityInfo.packageName;
    }

    private static boolean isSystemAppWithoutLauncherIntent(ApplicationInfo applicationInfo, PackageManager packageManager) {
        return (applicationInfo.flags & 1) != 0 && packageManager.queryIntentActivities(new Intent("android.intent.action.MAIN").setPackage(applicationInfo.packageName).addCategory("android.intent.category.LAUNCHER"), 269221888).isEmpty();
    }

    static void resetForTest() {
        sInstance = null;
    }
}
