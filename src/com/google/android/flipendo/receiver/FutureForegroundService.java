package com.google.android.flipendo.receiver;

import android.app.Notification;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.hardware.google.pixel.vendor.PixelAtoms$FlipendoUIElementAction$Action;
import android.hardware.google.pixel.vendor.PixelAtoms$FlipendoUIElementAction$UIElement;
import android.os.IBinder;
import android.util.Log;
import com.android.settingslib.fuelgauge.BatteryUtils;
import com.google.android.flipendo.R;
import com.google.android.flipendo.logging.WestworldLogger;
import com.google.android.flipendo.notification.AppChannels;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;
import java.util.HashSet;
import java.util.Set;


public final class FutureForegroundService extends Service {
    private static final Object sFutureListLock = new Object();

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        startForeground(R.id.service_notification_id, buildForegroundNotification(), 1024);
        WestworldLogger.logFlipendoUIElementAction(PixelAtoms$FlipendoUIElementAction$UIElement.NOTIFICATION_SETTINGS_UPDATE, PixelAtoms$FlipendoUIElementAction$Action.SHOWN);
        String action = intent.getAction();
        if ("stop_service".equals(action)) {
            Log.d("FutureFgSvc", "Stopping service...");
            stopSelf();
            return 2;
        }
        if (!"start_service".equals(action)) {
            Log.w("FutureFgSvc", "No action (or unknown) passed in. Assume START_SERVICE intended");
        }
        Log.d("FutureFgSvc", "Starting service...");
        if (BatteryUtils.isAdditionalProfile(getApplicationContext())) {
            Log.w("FutureFgSvc", "Not running service on an additional profile.");
            stopSelf();
            return 2;
        }
        synchronized (sFutureListLock) {
            try {
                if (!FutureHolder.isHolderEmpty()) {
                    return 2;
                }
                Log.w("FutureFgSvc", "Service started without a future to hold");
                stopSelf();
                return 2;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        super.onDestroy();
        stopForeground(true);
    }

    static void startService(Context context) {
        Intent intent = new Intent(context, (Class<?>) FutureForegroundService.class);
        intent.setAction("start_service");
        context.startForegroundService(intent);
    }


    public static void stopService(Context context) {
        Intent intent = new Intent(context, (Class<?>) FutureForegroundService.class);
        intent.setAction("stop_service");
        context.startForegroundService(intent);
    }

    public static void handOverFuture(final Context context, final ListenableFuture listenableFuture) {
        FutureHolder.holdFuture(listenableFuture);
        Futures.addCallback(listenableFuture, new FutureCallback() { // from class: com.google.android.flipendo.receiver.FutureForegroundService.1
            @Override // com.google.common.util.concurrent.FutureCallback
            public void onSuccess(Object obj) {
                synchronized (FutureForegroundService.sFutureListLock) {
                    try {
                        Log.d("FutureFgSvc", "Future succeeded in service");
                        FutureHolder.removeCompletedFuture(listenableFuture);
                        if (FutureHolder.isHolderEmpty()) {
                            Log.d("FutureFgSvc", "No more futures being held, stopping service");
                            FutureForegroundService.stopService(context);
                        }
                    } catch (Throwable th) {
                        throw th;
                    }
                }
            }

            @Override // com.google.common.util.concurrent.FutureCallback
            public void onFailure(Throwable th) {
                Log.e("FutureFgSvc", "Future failed in service, will stop and throw");
                FutureForegroundService.stopService(context);
                throw new RuntimeException(th);
            }
        }, MoreExecutors.directExecutor());
        if (!listenableFuture.isCancelled() && !listenableFuture.isDone()) {
            Log.d("FutureFgSvc", "Starting service to hold future");
            startService(context);
        } else {
            Log.d("FutureFgSvc", "Future was already cancelled or done, not starting service.");
        }
    }

    private Notification buildForegroundNotification() {
        return new Notification.Builder(this, AppChannels.SYSTEM.createNotificationChannel(getApplicationContext())).setSmallIcon(R.drawable.ic_battery_saver).setContentTitle(getString(R.string.service_notification_title)).setProgress(0, 0, true).build();
    }

    enum FutureHolder {
        INSTANCE;

        private Set mFutures;

        static boolean isHolderEmpty() {
            boolean z;
            synchronized (FutureForegroundService.sFutureListLock) {
                try {
                    Set set = INSTANCE.mFutures;
                    z = set == null || set.isEmpty();
                } catch (Throwable th) {
                    throw th;
                }
            }
            return z;
        }

        static void holdFuture(ListenableFuture listenableFuture) {
            synchronized (FutureForegroundService.sFutureListLock) {
                try {
                    FutureHolder futureHolder = INSTANCE;
                    if (futureHolder.mFutures == null) {
                        futureHolder.mFutures = new HashSet();
                    }
                    futureHolder.mFutures.add(listenableFuture);
                } catch (Throwable th) {
                    throw th;
                }
            }
        }

        public static void removeCompletedFuture(ListenableFuture listenableFuture) {
            synchronized (FutureForegroundService.sFutureListLock) {
                try {
                    FutureHolder futureHolder = INSTANCE;
                    Set set = futureHolder.mFutures;
                    if (set == null) {
                        return;
                    }
                    set.remove(listenableFuture);
                    if (futureHolder.mFutures.isEmpty()) {
                        futureHolder.mFutures = null;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }

        static void resetFutures() {
            synchronized (FutureForegroundService.sFutureListLock) {
                INSTANCE.mFutures = null;
            }
        }
    }
}
