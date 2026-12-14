package com.google.android.flipendo.suspend;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.SuspendDialogInfo;
import android.hardware.google.pixel.vendor.PixelAtoms$FlipendoAppUnsuspended$Type;
import android.hardware.google.pixel.vendor.PixelAtoms$FlipendoWorkProfileTurnedOff$Type;
import android.os.UserHandle;
import android.os.UserManager;
import android.util.ArrayMap;
import android.util.Log;
import com.google.android.flipendo.InternalStateController;
import com.google.android.flipendo.R;
import com.google.android.flipendo.appactivity.AppActivityManager;
import com.google.android.flipendo.bugreport.HistoricalLogUtil;
import com.google.android.flipendo.clock.Clock;
import com.google.android.flipendo.logging.WestworldLogger;
import com.google.android.flipendo.notification.TurnWorkProfileBackOnNotification;
import com.google.android.flipendo.settings.SettingsController;
import com.google.android.flipendo.utils.AllowedAppsUtils;
import com.google.android.flipendo.utils.DeviceConfigUtils;
import com.google.android.flipendo.utils.LogUtils;
import com.google.android.flipendo.workprofile.UpdateWorkProfileStateBroadcastReceiver;
import com.google.android.flipendo.workprofile.WorkProfileManager;
import com.google.android.flipendo.workprofile.WorkProfileManagerImpl;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import java.io.PrintWriter;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.stream.Collectors;


public final class SuspensionManager {
    private static SuspensionManager sInstance;
    static Duration sUnsuspendDuration;
    private final AlarmManager mAlarmManager;
    private final AppActivityManager mAppActivityManager;
    private final AppColorManager mAppColorManager;
    private final AppListFetcher mAppListFetcher;
    private Clock mClock;
    private final Context mContext;
    private final InternalStateController mInternalStateController;
    private final PackageManager mPackageManager;
    private final SettingsController mSettingsController;
    private final Map mUserToContextMap = new ArrayMap();
    private WorkProfileManager mWorkProfileManager;
    private static final Duration WARNING_DURATION = Duration.ofMinutes(1);
    private static final Duration CLEANUP_DELAY = Duration.ofMinutes(1);
    private static final Duration DELAYED_SUSPEND_DURATION = Duration.ofMinutes(2);
    private static final long ONE_MINUTE_MS = Duration.ofMinutes(1).toMillis();
    private static final long ONE_SECOND_MS = Duration.ofSeconds(1).toMillis();
    private static final int CLEANUP_INTENT_REQUEST_CODE = "CLEANUP".hashCode();
    private static final int WORK_PROFILE_UPDATE_REQUEST_CODE = "WORK_PROFILE".hashCode();

    public static synchronized SuspensionManager getInstance(Context context) {
        SuspensionManager suspensionManager;
        try {
            suspensionManager = sInstance;
            if (suspensionManager == null) {
                suspensionManager = new SuspensionManager(context);
            }
            sInstance = suspensionManager;
        } catch (Throwable th) {
            throw th;
        }
        return suspensionManager;
    }

    private SuspensionManager(Context context) {
        Context applicationContext = context.getApplicationContext();
        this.mContext = applicationContext;
        this.mAlarmManager = (AlarmManager) applicationContext.getSystemService(AlarmManager.class);
        this.mAppActivityManager = AppActivityManager.getInstance(context);
        this.mAppColorManager = AppColorManager.getInstance(applicationContext);
        this.mAppListFetcher = AppListFetcher.getInstance(applicationContext);
        this.mWorkProfileManager = WorkProfileManagerImpl.getInstance(applicationContext);
        this.mPackageManager = applicationContext.getPackageManager();
        this.mSettingsController = SettingsController.getInstance(applicationContext);
        this.mInternalStateController = InternalStateController.getInstance(applicationContext);
        sUnsuspendDuration = Duration.ofMinutes(Math.max(DeviceConfigUtils.getResuspendDelayMinutes(), 3));
        this.mClock = Clock.SYSTEM;
    }

    public void suspendAllApps() {
        suspend(this.mAppListFetcher.getAllPackagesToSuspend(), false);
        if (AllowedAppsUtils.isWorkProfileTabEnable(this.mContext)) {
            suspendForWork(this.mAppListFetcher.getAllPackagesToSuspendForWork(), false);
        }
    }

    public void suspendTerminatorModeApps() {
        suspend(this.mAppListFetcher.getTerminatorModePackagesToSuspend(), true);
    }

    public void recoverSuspendAppsFromTerminatorMode() {
        ImmutableSet terminatorModePackagesToSuspend = this.mAppListFetcher.getTerminatorModePackagesToSuspend();
        final ImmutableSet allPackagesToSuspend = this.mAppListFetcher.getAllPackagesToSuspend();
        Set set = (Set) terminatorModePackagesToSuspend.stream().filter(new Predicate() { // from class: com.google.android.flipendo.suspend.SuspensionManager$$ExternalSyntheticLambda10
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return SuspensionManager.m238$r8$lambda$soc9j3yLR0T3Y8lTe4DeCgu2G4(allPackagesToSuspend, (String) obj);
            }
        }).collect(Collectors.toSet());
        if (set.isEmpty()) {
            return;
        }
        unsuspend(this.mContext, (String[]) set.toArray(new IntFunction() { // from class: com.google.android.flipendo.suspend.SuspensionManager$$ExternalSyntheticLambda11
            @Override // java.util.function.IntFunction
            public final Object apply(int i) {
                return SuspensionManager.m237$r8$lambda$ccc756lvxhxiXHvCNI2BRNeUF4(i);
            }
        }), false);
    }

    public static /* synthetic */ boolean m238$r8$lambda$soc9j3yLR0T3Y8lTe4DeCgu2G4(Set set, String str) {
        return !set.contains(str);
    }

    public static /* synthetic */ String[] m237$r8$lambda$ccc756lvxhxiXHvCNI2BRNeUF4(int i) {
        return new String[i];
    }

    public void suspend(String str) {
        suspend(str, true, false);
    }

    public void suspendWithoutAllowListCheck(String str) {
        Log.i("SuspensionManager", "suspendWithoutAllowListCheck: " + str);
        if (str.contains("|")) {
            Log.i("SuspensionManager", "select work app to suspend: ".concat(str));
            suspendForWork(Set.of(AllowedAppsUtils.getPackageName(str)), true);
        } else {
            suspend(str, true, true);
        }
    }

    private void suspend(String str, boolean z, boolean z2) {
        Log.i("SuspensionManager", "suspend: " + str);
        if (!z2 && !this.mAppListFetcher.shouldSuspendPackage(str)) {
            Log.d("SuspensionManager", str + " will not be suspended because it's either allowed or skipped.");
            return;
        }
        cancelResuspend(str);
        suspend(ImmutableSet.of((Object) str), z);
    }

    private void suspend(Set set, final boolean z) {
        if (!this.mInternalStateController.isFlipendoEnabled()) {
            Log.w("SuspensionManager", "Flipendo is off. Not suspending.");
            return;
        }
        HistoricalLogUtil.logSuspendState(this.mContext, true);
        final ImmutableSet foregroundPackages = this.mAppActivityManager.getForegroundPackages();
        Log.d("SuspensionManager", "packagesWithProcessInForeground = " + foregroundPackages);
        final ArrayList arrayList = new ArrayList();
        String[] strArr = (String[]) set.stream().filter(new Predicate() { // from class: com.google.android.flipendo.suspend.SuspensionManager$$ExternalSyntheticLambda2
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return SuspensionManager.$r8$lambda$LpeIXRAkjumWb4x6PWu9Qz7IYc0(z, foregroundPackages, arrayList, (String) obj);
            }
        }).toArray(new IntFunction() { // from class: com.google.android.flipendo.suspend.SuspensionManager$$ExternalSyntheticLambda3
            @Override // java.util.function.IntFunction
            public final Object apply(int i) {
                return SuspensionManager.$r8$lambda$Yf9Er9m3RPWKX4x9czZUKwR_YDo(i);
            }
        });
        Log.d("SuspensionManager", "Suspending apps ...");
        LogUtils.logLongMessage(3, "SuspensionManager", Arrays.toString(strArr));
        String[] packagesSuspended = this.mPackageManager.setPackagesSuspended(strArr, true, null, null, getSuspendDialogInfo());
        if (packagesSuspended.length != 0) {
            Log.w("SuspensionManager", "Apps not suspended ... ");
            LogUtils.logLongMessage(5, "SuspensionManager", Arrays.toString(packagesSuspended));
        }
        ImmutableSet immutableSetCopyOf = ImmutableSet.copyOf(packagesSuspended);
        for (String str : strArr) {
            if (!immutableSetCopyOf.contains(str)) {
                if (this.mAppColorManager.isAppGrayscale(str)) {
                    this.mAppColorManager.unsetAppGrayscaleForSuspend(str);
                } else {
                    Log.i("SuspensionManager", "App " + str + " is not currently grayscale, not clearing");
                }
            }
        }
        if (!arrayList.isEmpty()) {
            ImmutableList immutableListCopyOf = ImmutableList.copyOf(this.mAppListFetcher.identifyUnsuspendablePackages((String[]) arrayList.toArray(new String[arrayList.size()])));
            if (!immutableListCopyOf.isEmpty()) {
                Log.w("SuspensionManager", "asked to suspend unsuspendable packages. Skipping: " + immutableListCopyOf);
                arrayList.removeAll(immutableListCopyOf);
            }
        }
        arrayList.forEach(new Consumer() { // from class: com.google.android.flipendo.suspend.SuspensionManager$$ExternalSyntheticLambda4
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$suspend$4((String) obj);
            }
        });
    }

    public static /* synthetic */ boolean $r8$lambda$LpeIXRAkjumWb4x6PWu9Qz7IYc0(boolean z, ImmutableSet immutableSet, List list, String str) {
        boolean z2 = z || !immutableSet.contains(str);
        if (!z2) {
            list.add(str);
        }
        return z2;
    }

    public static /* synthetic */ String[] $r8$lambda$Yf9Er9m3RPWKX4x9czZUKwR_YDo(int i) {
        return new String[i];
    }


    public /* synthetic */ void lambda$suspend$4(String str) {
        getInstance(this.mContext).keepAppUnpaused(str);
    }

    private void suspendForWork(Set set, final boolean z) {
        Log.d("SuspensionManager", "suspendForWork...");
        if (!this.mInternalStateController.isFlipendoEnabled()) {
            Log.w("SuspensionManager", "Flipendo is off. Not suspending.");
            return;
        }
        UserHandle managedProfile = AllowedAppsUtils.getManagedProfile(this.mContext);
        if (managedProfile == null) {
            Log.d("SuspensionManager", "Work profile does not exist! Not suspending for work.");
            return;
        }
        HistoricalLogUtil.logSuspendState(this.mContext, true);
        final ImmutableSet foregroundPackages = this.mAppActivityManager.getForegroundPackages(managedProfile.getIdentifier());
        Log.d("SuspensionManager", "packagesWithProcessInForegroundForWork = " + foregroundPackages);
        String[] strArr = (String[]) set.stream().filter(new Predicate() { // from class: com.google.android.flipendo.suspend.SuspensionManager$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return SuspensionManager.$r8$lambda$RedEgSq5CAiFOn20LGdzpzqOKv8(z, foregroundPackages, (String) obj);
            }
        }).toArray(new IntFunction() { // from class: com.google.android.flipendo.suspend.SuspensionManager$$ExternalSyntheticLambda1
            @Override // java.util.function.IntFunction
            public final Object apply(int i) {
                return SuspensionManager.$r8$lambda$sI1un6jNa_lz7e4DpEDDYUKtftg(i);
            }
        });
        Log.d("SuspensionManager", "Suspending work apps ...");
        LogUtils.logLongMessage(3, "SuspensionManager", Arrays.toString(strArr));
        String[] packagesSuspended = getContextAsUser(managedProfile.getIdentifier()).getPackageManager().setPackagesSuspended(strArr, true, null, null, getSuspendDialogInfo());
        if (packagesSuspended.length != 0) {
            Log.w("SuspensionManager", "Work apps not suspended ... ");
            LogUtils.logLongMessage(5, "SuspensionManager", Arrays.toString(packagesSuspended));
        }
        this.mAppActivityManager.resetForegroundPackagesMaps();
    }

    public static /* synthetic */ boolean $r8$lambda$RedEgSq5CAiFOn20LGdzpzqOKv8(boolean z, ImmutableSet immutableSet, String str) {
        return z || !immutableSet.contains(str);
    }

    public static /* synthetic */ String[] $r8$lambda$sI1un6jNa_lz7e4DpEDDYUKtftg(int i) {
        return new String[i];
    }

    public void unsuspendAllApps(Context context) {
        boolean zIsUserUnlocked = ((UserManager) context.getSystemService(UserManager.class)).isUserUnlocked();
        boolean z = !zIsUserUnlocked;
        if (zIsUserUnlocked) {
            cancelAllResuspensionTimers();
        }
        unsuspend(context, getInstalledApplications(this.mContext), z);
        if (AllowedAppsUtils.isWorkProfileTabEnable(this.mContext)) {
            unsuspendAllAppsForWork(z);
        }
    }

    private void unsuspendAllAppsForWork(boolean z) {
        int workProfileUserId = AllowedAppsUtils.getWorkProfileUserId(this.mContext);
        if (workProfileUserId == -10000) {
            Log.d("SuspensionManager", "Work profile is null, skipping work apps un-suspension...");
        } else {
            Context contextAsUser = getContextAsUser(workProfileUserId);
            unsuspend(contextAsUser, getInstalledApplications(contextAsUser), z);
        }
    }

    public void unsuspend(String str) {
        if (str.contains("|")) {
            String[] strArrSplit = str.split("\\|");
            if (strArrSplit.length != 2) {
                return;
            }
            unsuspend(getContextAsUser(Integer.valueOf(strArrSplit[0]).intValue()), new String[]{strArrSplit[1]}, false);
            return;
        }
        cancelResuspend(str);
        unsuspend(this.mContext, new String[]{str}, false);
    }

    private void unsuspend(Context context, String[] strArr, boolean z) {
        Log.d("SuspensionManager", "Unsuspending apps... ");
        LogUtils.logLongMessage(3, "SuspensionManager", Arrays.toString(strArr));
        HistoricalLogUtil.logSuspendState(this.mContext, false);
        String[] packagesSuspended = context.getPackageManager().setPackagesSuspended(strArr, false, null, null, null);
        if (packagesSuspended.length != 0) {
            Log.w("SuspensionManager", "Apps not unsuspended...");
            LogUtils.logLongMessage(5, "SuspensionManager", Arrays.toString(packagesSuspended));
        }
        if (z) {
            return;
        }
        getInstance(context).updateCleanupTimer();
    }

    private SuspendDialogInfo getSuspendDialogInfo() {
        return new SuspendDialogInfo.Builder().setTitle(R.string.suspend_dialog_title).setMessage(R.string.suspend_dialog_text).setNeutralButtonText(R.string.suspend_dialog_no).setNeutralButtonAction(1).build();
    }

    public void queueResuspend(String str) {
        queueResuspend(str, calculateResuspendTime(sUnsuspendDuration));
    }

    public void pauseWorkProfile() {
        if (DeviceConfigUtils.isWorkProfileTabEnabled()) {
            Log.i("SuspensionManager", "Work profile tab is enabled. Skip the pause.");
            return;
        }
        if (!DeviceConfigUtils.getIsWorkProfileLeverEnabled()) {
            Log.i("SuspensionManager", "Not touching work profile");
            return;
        }
        if (!this.mWorkProfileManager.isWorkProfilePresentAndOn()) {
            Log.i("SuspensionManager", "No work profile or work profile is off");
            return;
        }
        if (this.mSettingsController.shouldIgnoreWorkProfile()) {
            Log.i("SuspensionManager", "Work profile lever disabled by user");
            return;
        }
        if (this.mWorkProfileManager.isWorkAppInForeground()) {
            Log.i("SuspensionManager", "Do not turn off work profile for this session");
            getInstance(this.mContext).keepAppUnpaused("WORK_PROFILE");
        } else {
            Log.i("SuspensionManager", "Turning off work profile now");
            this.mWorkProfileManager.turnOffWorkProfile();
            WestworldLogger.logWorkProfileTurnedOff(PixelAtoms$FlipendoWorkProfileTurnedOff$Type.RIGHT_AWAY);
        }
    }

    public void updateWorkProfileState() {
        if (!getWorkProfilePauseTimestamp().isPresent()) {
            Log.w("SuspensionManager", "Unexpected state for work profile timer");
            return;
        }
        if (this.mInternalStateController.hasWorkProfileWarningPosted()) {
            Log.i("SuspensionManager", "Work profile warning already posted");
            cancelWorkProfilePause();
            this.mWorkProfileManager.turnOffWorkProfile();
            WestworldLogger.logWorkProfileTurnedOff(PixelAtoms$FlipendoWorkProfileTurnedOff$Type.AFTER_DELAY);
            return;
        }
        Log.i("SuspensionManager", "Showing work profile warning");
        long jLongValue = ((Long) getWorkProfilePauseTimestamp().get()).longValue();
        showWorkProfileWarningNotification(jLongValue);
        startWorkProfileUpdateTimer(jLongValue);
    }

    void cancelResuspend(String str) {
        cancelResuspend(str, true);
    }

    private void cancelResuspend(String str, boolean z) {
        cancelUpdateStateTimer(str);
        this.mInternalStateController.clearResuspendState(str);
        this.mAppColorManager.unsetAppGrayscale(str);
        if (z) {
            updateCleanupTimer();
        }
    }

    public void cancelAllResuspensionTimers() {
        Log.i("SuspensionManager", "cancelAllResuspensionTimers");
        cancelAllResuspensionTimers(ImmutableSet.copyOf((Collection) this.mInternalStateController.getAllResuspendTimestamps().keySet()));
    }

    public void restoreWorkProfile() {
        if (DeviceConfigUtils.isWorkProfileTabEnabled()) {
            return;
        }
        cancelWorkProfilePause();
        if (!this.mInternalStateController.shouldTurnWorkProfileBackOn()) {
            Log.i("SuspensionManager", "No need to touch work profile");
        } else {
            this.mWorkProfileManager.restoreWorkProfile();
        }
    }

    public void cancelWorkProfilePause() {
        Log.i("SuspensionManager", "cancelWorkProfilePause");
        cancelWorkProfileUpdateTimer();
        this.mInternalStateController.clearWorkProfileState();
        updateCleanupTimer();
    }

    private void cancelAllResuspensionTimers(Collection collection) {
        Iterator it = collection.iterator();
        while (it.hasNext()) {
            String str = (String) it.next();
            Log.i("SuspensionManager", "Cancelling " + str);
            cancelResuspend(str, false);
        }
        updateCleanupTimer();
    }

    void updateResuspendState(String str) {
        if (!InternalStateController.getInstance(this.mContext).isFlipendoEnabled()) {
            Log.w("SuspensionManager", "Not updating state");
            cancelAllResuspensionTimers();
            return;
        }
        Optional resuspendTimestamp = getResuspendTimestamp(str);
        if (!resuspendTimestamp.isPresent()) {
            Log.w("SuspensionManager", "Bad state while updating " + str);
            cancelResuspend(str);
            return;
        }
        if (this.mInternalStateController.hasResuspendWarningNotificationPosted(str)) {
            Log.i("SuspensionManager", "Notification has been shown for " + str);
            suspend(str);
            return;
        }
        if (this.mClock.elapsedRealtime() > ((Long) resuspendTimestamp.get()).longValue()) {
            Log.i("SuspensionManager", "Resuspension expired for " + str);
            suspend(str);
            return;
        }
        showWarningNotification(str);
    }

    public void keepAppUnpaused(String str) {
        cancelResuspend(str);
        WestworldLogger.logFlipendoAppUnsuspended(str, this.mContext, PixelAtoms$FlipendoAppUnsuspended$Type.KEPT_UNPAUSED_FOR_SESSION);
    }

    public void keepWorkProfileUnpaused() {
        cancelWorkProfilePause();
    }

    public void onWorkProfileTurnedOff() {
        if (getWorkProfilePauseTimestamp().isPresent()) {
            cancelWorkProfilePause();
            this.mInternalStateController.setTurnedOffWorkProfile(true);
            WestworldLogger.logWorkProfileTurnedOff(PixelAtoms$FlipendoWorkProfileTurnedOff$Type.MANUALLY);
        }
    }

    public void onWorkProfileTurnedOn() {
        TurnWorkProfileBackOnNotification.hide(this.mContext);
    }

    void cleanUpMissedResuspensionTriggers() {
        ImmutableMap immutableMapCopyOf = ImmutableMap.copyOf((Map) this.mInternalStateController.getAllResuspendTimestamps());
        if (immutableMapCopyOf.isEmpty() && !getWorkProfilePauseTimestamp().isPresent()) {
            Log.w("SuspensionManager", "cleanUpMissedResuspensionTriggers no longer needed.");
            updateCleanupTimer();
            return;
        }
        if (this.mClock.elapsedRealtime() < Math.max(((Long) immutableMapCopyOf.values().stream().max(new SuspensionManager$$ExternalSyntheticLambda8()).orElse(0L)).longValue(), ((Long) getWorkProfilePauseTimestamp().orElse(0L)).longValue())) {
            Log.w("SuspensionManager", "cleanUpMissedResuspensionTriggers triggered early.");
            updateCleanupTimer();
            return;
        }
        Log.i("SuspensionManager", "cleanUpMissedResuspensionTriggers");
        ImmutableSet immutableSetKeySet = immutableMapCopyOf.keySet();
        cancelAllResuspensionTimers(immutableSetKeySet);
        UnmodifiableIterator it = immutableSetKeySet.iterator();
        while (it.hasNext()) {
            suspend((String) it.next());
        }
        getWorkProfilePauseTimestamp().ifPresent(new Consumer() { // from class: com.google.android.flipendo.suspend.SuspensionManager$$ExternalSyntheticLambda9
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$cleanUpMissedResuspensionTriggers$7((Long) obj);
            }
        });
        cancelWorkProfilePause();
    }


    public /* synthetic */ void lambda$cleanUpMissedResuspensionTriggers$7(Long l) {
        this.mWorkProfileManager.turnOffWorkProfile();
        WestworldLogger.logWorkProfileTurnedOff(PixelAtoms$FlipendoWorkProfileTurnedOff$Type.AFTER_DELAY);
    }

    private void queueResuspend(String str, long j) {
        Log.i("SuspensionManager", "queueResuspend " + str + " at " + j);
        this.mInternalStateController.setResuspendTimestamp(str, j);
        startUpdateStateTimer(str, j - WARNING_DURATION.toMillis());
        updateCleanupTimer();
    }

    private void startUpdateStateTimer(String str, long j) {
        Log.i("SuspensionManager", "startUpdateStateTimer " + str + " at " + j);
        this.mAlarmManager.setExact(3, j, getUpdateStateIntent(str));
    }

    private void startWorkProfileUpdateTimer(long j) {
        Log.i("SuspensionManager", "startWorkProfileUpdateTimer at " + j);
        this.mAlarmManager.setExact(3, j, getUpdateWorkProfileIntent());
    }

    private void cancelUpdateStateTimer(String str) {
        this.mAlarmManager.cancel(getUpdateStateIntent(str));
    }

    private void cancelWorkProfileUpdateTimer() {
        this.mAlarmManager.cancel(getUpdateWorkProfileIntent());
    }

    private PendingIntent getUpdateStateIntent(String str) {
        return PendingIntent.getBroadcast(this.mContext, getUpdateStateIntentRequestCode(str), new Intent("com.google.android.flipendo.suspend.UPDATE").setClass(this.mContext, UpdateResuspendStateBroadcastReceiver.class).setPackage(this.mContext.getPackageName()).setFlags(268435456).putExtra("android.intent.extra.PACKAGE_NAME", str), 201326592);
    }

    private PendingIntent getUpdateWorkProfileIntent() {
        return PendingIntent.getBroadcast(this.mContext, WORK_PROFILE_UPDATE_REQUEST_CODE, new Intent("com.google.android.flipendo.workprofile.UPDATE").setClass(this.mContext, UpdateWorkProfileStateBroadcastReceiver.class).setFlags(268435456).setPackage(this.mContext.getPackageName()), 201326592);
    }

    private void updateCleanupTimer() {
        Log.i("SuspensionManager", "updateCleanupTimer");
        final HashSet hashSet = new HashSet(this.mInternalStateController.getAllResuspendTimestamps().values());
        getWorkProfilePauseTimestamp().ifPresent(new Consumer() { // from class: com.google.android.flipendo.suspend.SuspensionManager$$ExternalSyntheticLambda7
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                hashSet.add((Long) obj);
            }
        });
        if (hashSet.isEmpty()) {
            Log.i("SuspensionManager", "cancelling cleanup timer");
            cancelCleanupTimer();
            return;
        }
        long jLongValue = ((Long) hashSet.stream().max(new SuspensionManager$$ExternalSyntheticLambda8()).get()).longValue() + CLEANUP_DELAY.toMillis();
        Log.i("SuspensionManager", "setting cleanup timer for " + jLongValue);
        this.mAlarmManager.setExactAndAllowWhileIdle(3, jLongValue, getCleanupIntent());
    }

    private void cancelCleanupTimer() {
        this.mAlarmManager.cancel(getCleanupIntent());
    }

    private PendingIntent getCleanupIntent() {
        return PendingIntent.getBroadcast(this.mContext, CLEANUP_INTENT_REQUEST_CODE, new Intent("com.google.android.flipendo.suspend.CLEANUP").setClass(this.mContext, UpdateResuspendStateBroadcastReceiver.class).setFlags(268435456).setPackage(this.mContext.getPackageName()), 201326592);
    }

    private void showWorkProfileWarningNotification(long j) {
        Log.i("SuspensionManager", "showWorkProfileWarningNotification");
        this.mInternalStateController.setWorkProfileWarningPosted();
    }

    private void showWarningNotification(String str) {
        Log.i("SuspensionManager", "showWarningNotification " + str);
        Optional resuspendTimestamp = getResuspendTimestamp(str);
        if (!resuspendTimestamp.isPresent()) {
            Log.w("SuspensionManager", "Bad state trying to show warning for " + str);
            cancelResuspend(str);
            return;
        }
        this.mInternalStateController.setResuspendWarningNotificationPosted(str);
        startUpdateStateTimer(str, ((Long) resuspendTimestamp.get()).longValue());
        this.mAppColorManager.setAppGrayscale(str);
    }

    long calculateResuspendTime(Duration duration) {
        return (this.mClock.elapsedRealtime() - (this.mClock.currentTimeMillis() % ONE_MINUTE_MS)) + duration.toMillis() + ONE_SECOND_MS;
    }

    public Optional getResuspendTimestamp(String str) {
        try {
            if (this.mContext.getPackageManager().isPackageSuspended(str)) {
                Log.w("SuspensionManager", "App already suspended.");
                return Optional.empty();
            }
            return this.mInternalStateController.getResuspendTimestamp(str);
        } catch (PackageManager.NameNotFoundException unused) {
            Log.w("SuspensionManager", "App not found. Ignoring.");
            return Optional.empty();
        }
    }

    Optional getWorkProfilePauseTimestamp() {
        return this.mInternalStateController.getWorkProfilePauseTimestamp();
    }

    private static int getUpdateStateIntentRequestCode(String str) {
        return (str + ".resuspend").hashCode();
    }

    public void overrideWorkProfileManager(WorkProfileManager workProfileManager) {
        this.mWorkProfileManager = workProfileManager;
    }

    void overrideClock(Clock clock) {
        this.mClock = clock;
    }

    public void resetForTest() {
        cancelAllResuspensionTimers();
        cancelWorkProfilePause();
        sInstance = null;
        AppListFetcher.resetForTest();
    }

    public void dump(PrintWriter printWriter) {
        printWriter.println("\tSuspend packages:");
        ImmutableSet allPackagesToSuspend = this.mAppListFetcher.getAllPackagesToSuspend();
        if (allPackagesToSuspend == null || allPackagesToSuspend.isEmpty()) {
            return;
        }
        UnmodifiableIterator it = allPackagesToSuspend.iterator();
        while (it.hasNext()) {
            String str = (String) it.next();
            try {
                if (this.mPackageManager.isPackageSuspended(str)) {
                    printWriter.println(str);
                }
            } catch (PackageManager.NameNotFoundException unused) {
            }
        }
    }

    private static String[] getInstalledApplications(Context context) {
        return (String[]) context.getPackageManager().getInstalledApplications(0).stream().map(new Function() { // from class: com.google.android.flipendo.suspend.SuspensionManager$$ExternalSyntheticLambda5
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((ApplicationInfo) obj).packageName;
            }
        }).toArray(new IntFunction() { // from class: com.google.android.flipendo.suspend.SuspensionManager$$ExternalSyntheticLambda6
            @Override // java.util.function.IntFunction
            public final Object apply(int i) {
                return SuspensionManager.m236$r8$lambda$ZghmJ6mKT2mnmIEfluXKwTfG7g(i);
            }
        });
    }

    public static /* synthetic */ String[] m236$r8$lambda$ZghmJ6mKT2mnmIEfluXKwTfG7g(int i) {
        return new String[i];
    }

    private Context getContextAsUser(int i) {
        Context context = (Context) this.mUserToContextMap.get(Integer.valueOf(i));
        if (context != null) {
            return context;
        }
        Context contextAsUser = AllowedAppsUtils.getContextAsUser(this.mContext, i);
        this.mUserToContextMap.put(Integer.valueOf(i), contextAsUser);
        return contextAsUser;
    }
}
