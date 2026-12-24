package com.google.android.flipendo;

import android.app.NotificationManager;
import android.content.Context;
import android.database.ContentObserver;
import android.net.TetheringManager;
import android.os.PowerManager;
import android.os.SystemClock;
import android.service.notification.StatusBarNotification;
import android.util.Log;
import com.android.settingslib.fuelgauge.BatteryUtils;
import com.google.android.flipendo.api.FlipendoStateApiContract;
import com.google.android.flipendo.bugreport.HistoricalLogUtil;
import com.google.android.flipendo.levers.SettingsLevers;
import com.google.android.flipendo.logging.WestworldLogger;
import com.google.android.flipendo.notification.TurnWorkProfileBackOnNotification;
import com.google.android.flipendo.settings.SettingsController;
import com.google.android.flipendo.settings.SettingsInjector;
import com.google.android.flipendo.suspend.SuspensionManager;
import com.google.android.flipendo.utils.DeviceConfigUtils;
import com.google.android.flipendo.utils.ThreadUtils;
import com.google.android.flipendo.workprofile.WorkProfileManager;
import com.google.common.base.Preconditions;
import com.google.common.util.concurrent.AsyncCallable;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
public final class BatterySaverManager {
    private static final Executor sSequentialExecutor = MoreExecutors.newSequentialExecutor(Executors.newFixedThreadPool(1));
    private static Optional sSingletonOptional;
    private final BatterySaverPolicyManager mBatterySaverPolicyManager;
    private final Context mContext;
    private AtomicBoolean mForceEnableFlipendo = new AtomicBoolean(false);
    private final InternalStateController mInternalStateController;
    private final NotificationManager mNotificationManager;
    private final PowerManager mPowerManager;
    private final SettingsController mSettingsController;
    private final SettingsLevers mSettingsLevers;
    private final SuspensionManager mSuspensionManager;
    private final TetheringManager mTetheringManager;

    public static synchronized Optional getInstance(Context context) {
        Optional optionalOf;
        try {
            if (sSingletonOptional == null) {
                Context applicationContext = context.getApplicationContext();
                if (BatteryUtils.isAdditionalProfile(applicationContext)) {
                    optionalOf = Optional.empty();
                } else {
                    optionalOf = Optional.of(new BatterySaverManager(applicationContext));
                }
                sSingletonOptional = optionalOf;
            }
        } catch (Throwable th) {
            throw th;
        }
        return sSingletonOptional;
    }

    BatterySaverManager(Context context) {
        this.mPowerManager = (PowerManager) context.getSystemService("power");
        this.mInternalStateController = InternalStateController.getInstance(context);
        this.mSettingsController = SettingsController.getInstance(context);
        this.mContext = context;
        this.mNotificationManager = (NotificationManager) context.getSystemService(NotificationManager.class);
        this.mSuspensionManager = SuspensionManager.getInstance(context);
        this.mSettingsLevers = SettingsLevers.getInstance(context);
        this.mTetheringManager = (TetheringManager) context.getSystemService(TetheringManager.class);
        this.mBatterySaverPolicyManager = BatterySaverPolicyManager.getInstance(context);
    }

    public ListenableFuture updateState(String str) {
        return updateState(str, false);
    }

    public ListenableFuture updateState(final String str, final boolean z) {
        Log.v("BatterySaverManager", "updateState() from " + str + " forceEnableFlipendo:" + this.mForceEnableFlipendo.get() + " forceUpdate:" + z);
        final long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (!ThreadUtils.isMainThread()) {
            Log.w("BatterySaverManager", "updateState not called from main thread. Current thread: " + Thread.currentThread().getName());
        }
        Preconditions.checkState(!WorkProfileManager.isWorkProfile(this.mContext));
        return Futures.submitAsync(new AsyncCallable() { // from class: com.google.android.flipendo.BatterySaverManager$$ExternalSyntheticLambda1
            @Override // com.google.common.util.concurrent.AsyncCallable
            public final ListenableFuture call() {
                return BatterySaverManager.this.lambda$updateState$0(jElapsedRealtime, str, z);
            }
        }, sSequentialExecutor);
    }

    public /* synthetic */ ListenableFuture lambda$updateState$0(long j, String str, boolean z) {
        if (this.mSettingsController.isTerminatorModeEnabled()) {
            return Futures.immediateFuture(null);
        }
        if (this.mForceEnableFlipendo.get()) {
            enable(j, str);
            return Futures.immediateFuture(null);
        }
        boolean zIsPowerSaveMode = this.mPowerManager.isPowerSaveMode();
        if (!SettingsInjector.isSettingsComponentEnabled(this.mContext)) {
            Log.v("BatterySaverManager", "Flipendo settings injection is disabled");
            disable(j, zIsPowerSaveMode, str, z);
            return Futures.immediateFuture(null);
        }
        Log.v("BatterySaverManager", "Power save mode enabled = " + zIsPowerSaveMode);
        Log.v("BatterySaverManager", "Settings mode = " + this.mSettingsController.getSavedSavingsMode());
        if (!zIsPowerSaveMode) {
            disable(j, zIsPowerSaveMode, str, z);
            return Futures.immediateFuture(null);
        }
        int i = AnonymousClass1.$SwitchMap$com$google$android$flipendo$settings$SettingsController$SavingsMode[this.mSettingsController.getSavedSavingsMode().ordinal()];
        if (i != 1) {
            if (i == 2) {
                disable(j, zIsPowerSaveMode, str, z);
            } else if (i == 3) {
                enable(j, str);
            }
        } else if (!this.mInternalStateController.isFlipendoEnabled()) {
            BatterySaverUtils.sendUpdateIntent(this.mContext, zIsPowerSaveMode, false);
        }
        return Futures.immediateFuture(null);
    }

    abstract /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$google$android$flipendo$settings$SettingsController$SavingsMode;

        static {
            int[] iArr = new int[SettingsController.SavingsMode.values().length];
            $SwitchMap$com$google$android$flipendo$settings$SettingsController$SavingsMode = iArr;
            try {
                iArr[SettingsController.SavingsMode.ASK.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$google$android$flipendo$settings$SettingsController$SavingsMode[SettingsController.SavingsMode.MILD.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$google$android$flipendo$settings$SettingsController$SavingsMode[SettingsController.SavingsMode.AGGRESSIVE.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    public void recoverFlipendo(final String str) {
        final long jElapsedRealtime = SystemClock.elapsedRealtime();
        sSequentialExecutor.execute(new Runnable() { // from class: com.google.android.flipendo.BatterySaverManager$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                BatterySaverManager.this.lambda$recoverFlipendo$1(str, jElapsedRealtime);
            }
        });
    }


    public /* synthetic */ void lambda$recoverFlipendo$1(String str, long j) {
        this.mSuspensionManager.recoverSuspendAppsFromTerminatorMode();
        HistoricalLogUtil.writeLog(this.mContext, InternalState.ENABLED, str);
        WestworldLogger.logFlipendoEnabledAtom(true, WestworldLogger.FlipendoEnabledType.NORMAL);
        this.mContext.getContentResolver().notifyChange(FlipendoStateApiContract.IS_FLIPENDO_ENABLED_OBSERVABLE_URI, (ContentObserver) null, 32768);
        BatterySaverUtils.sendUpdateIntent(this.mContext, true, true);
        endTimerAndLog(true, j);
    }

    public void dump(PrintWriter printWriter) {
        if (!SettingsInjector.isSettingsComponentEnabled(this.mContext)) {
            printWriter.println("    Flipendo settings injection is disabled");
            return;
        }
        printWriter.println("    Power save mode enabled = " + this.mPowerManager.isPowerSaveMode());
        printWriter.println("    Settings mode = " + this.mSettingsController.getSavedSavingsMode());
        printWriter.println("    Flipendo enabled = " + this.mInternalStateController.isFlipendoEnabled());
    }

    public void setForceEnableFlipendo(boolean z) {
        this.mForceEnableFlipendo.set(z);
    }

    public void updateFlipendoMode(int i) {
        SettingsController.SavingsMode savingsMode;
        if (i == 0) {
            savingsMode = SettingsController.SavingsMode.MILD;
        } else if (i == 1) {
            savingsMode = SettingsController.SavingsMode.AGGRESSIVE;
        } else if (i == 2) {
            savingsMode = SettingsController.SavingsMode.ASK;
        } else {
            Log.v("BatterySaverManager", "Unsupported mode: " + i);
            return;
        }
        this.mSettingsController.setSavingsMode(savingsMode);
        updateState("FlipendoStateCP_updateMode");
    }

    public void removeAskSavingModeIfNeeded() {
        if (this.mSettingsController.getSavedSavingsMode().equals(SettingsController.SavingsMode.ASK)) {
            this.mSettingsController.setSavingsMode(SettingsController.SavingsMode.MILD);
        }
    }

    void enable(long j, String str) {
        Log.v("BatterySaverManager", "Enable called from " + str);
        TurnWorkProfileBackOnNotification.hide(this.mContext);
        if (this.mSettingsController.shouldExecuteTerminator()) {
            enableFlipendo(j, str, true);
            this.mSettingsController.setEnableTerminatorRequest(false);
            this.mSettingsController.setTerminatorModeEnabled(true);
        } else if (this.mInternalStateController.isFlipendoEnabled()) {
            Log.v("BatterySaverManager", "Flipendo is enabled no action needed");
            this.mForceEnableFlipendo.set(false);
        } else {
            enableFlipendo(j, str, false);
        }
    }

    private void enableFlipendo(long j, String str, boolean z) {
        Log.v("BatterySaverManager", "enableFlipendo() with terminatorMode: " + z);
        InternalStateController internalStateController = this.mInternalStateController;
        InternalState internalState = InternalState.ENABLED;
        internalStateController.setState(internalState);
        SuspensionManager suspensionManager = this.mSuspensionManager;
        if (z) {
            suspensionManager.suspendTerminatorModeApps();
        } else {
            suspensionManager.suspendAllApps();
        }
        this.mSuspensionManager.pauseWorkProfile();
        this.mSettingsLevers.enableLowPower();
        if (DeviceConfigUtils.getIsHotspotLeverEnabled()) {
            turnOffTethering();
        }
        HistoricalLogUtil.writeLog(this.mContext, internalState, str);
        WestworldLogger.logFlipendoEnabledAtom(true, WestworldLogger.FlipendoEnabledType.NORMAL);
        this.mBatterySaverPolicyManager.overrideBatterySaverPolicyForEBS();
        this.mContext.getContentResolver().notifyChange(FlipendoStateApiContract.IS_FLIPENDO_ENABLED_OBSERVABLE_URI, (ContentObserver) null, 32768);
        BatterySaverUtils.sendUpdateIntent(this.mContext, true, true);
        endTimerAndLog(true, j);
    }

    private void turnOffTethering() {
        this.mTetheringManager.stopAllTethering();
    }

    void disable(long j, boolean z, String str, boolean z2) {
        Log.v("BatterySaverManager", "Disable called from " + str);
        BatterySaverPolicyManager batterySaverPolicyManager = this.mBatterySaverPolicyManager;
        if (z) {
            batterySaverPolicyManager.overrideBatterySaverPolicy();
        } else {
            batterySaverPolicyManager.restoreBatterySaverPolicy();
        }
        BatterySaverUtils.sendUpdateIntent(this.mContext, z, false);
        if (!this.mInternalStateController.isFlipendoEnabled() && !z2) {
            Log.v("BatterySaverManager", "Flipendo is disabled no action needed");
            return;
        }
        Log.v("BatterySaverManager", "Flipendo will be disabled");
        this.mSuspensionManager.unsuspendAllApps(this.mContext);
        for (StatusBarNotification statusBarNotification : this.mNotificationManager.getActiveNotifications()) {
            Log.i("BatterySaverManager", "Found notification: " + statusBarNotification.getId());
            this.mNotificationManager.cancel(statusBarNotification.getId());
        }
        this.mSuspensionManager.restoreWorkProfile();
        this.mSettingsLevers.disableLowPower();
        InternalStateController internalStateController = this.mInternalStateController;
        InternalState internalState = InternalState.DISABLED;
        internalStateController.setState(internalState);
        this.mInternalStateController.clearAllResuspensionStorage();
        this.mContext.getContentResolver().notifyChange(FlipendoStateApiContract.IS_FLIPENDO_ENABLED_OBSERVABLE_URI, (ContentObserver) null, 32768);
        HistoricalLogUtil.writeLog(this.mContext, internalState, str);
        WestworldLogger.logFlipendoEnabledAtom(false, WestworldLogger.FlipendoEnabledType.NORMAL);
        endTimerAndLog(false, j);
    }

    private static void endTimerAndLog(boolean z, long j) {
        long jElapsedRealtime = SystemClock.elapsedRealtime() - j;
        WestworldLogger.logFlipendoUpdateTimeElapsed(z, jElapsedRealtime);
        Log.v("BatterySaverManager", String.format(Locale.ROOT, "Flipendo state change to %s has finished in %d ms", z ? "enable" : "disable", Long.valueOf(jElapsedRealtime)));
    }
}
