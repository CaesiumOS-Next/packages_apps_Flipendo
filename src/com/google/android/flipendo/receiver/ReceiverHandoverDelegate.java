package com.google.android.flipendo.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.util.Log;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;


public final class ReceiverHandoverDelegate {
    static final Duration DELAY_TO_STARTING_SERVICE = Duration.ofSeconds(6);
    private BroadcastReceiver.PendingResult mPendingResult;
    private ScheduledFuture mScheduledFuture;
    private final ListenableFuture mWorkToDo;
    private final Object mPendingResultLock = new Object();
    public final ScheduledExecutorService mExecutor = Executors.newSingleThreadScheduledExecutor();

    public ReceiverHandoverDelegate(ListenableFuture listenableFuture) {
        this.mWorkToDo = listenableFuture;
    }

    public void onReceive(BroadcastReceiver broadcastReceiver, final Context context) {
        synchronized (this.mPendingResultLock) {
            this.mPendingResult = broadcastReceiver.goAsync();
        }
        Futures.addCallback(this.mWorkToDo, new FutureCallback() { // from class: com.google.android.flipendo.receiver.ReceiverHandoverDelegate.1
            @Override // com.google.common.util.concurrent.FutureCallback
            public void onSuccess(Object obj) {
                Log.d("ReceiverDelegate", "Future succeeded in receiver");
                ReceiverHandoverDelegate.this.cancelScheduledFuture();
                ReceiverHandoverDelegate.this.finishReceiverAsync();
            }

            @Override // com.google.common.util.concurrent.FutureCallback
            public void onFailure(Throwable th) {
                Log.e("ReceiverDelegate", "Future failed in receiver");
                throw new RuntimeException(th);
            }
        }, MoreExecutors.directExecutor());
        this.mScheduledFuture = this.mExecutor.schedule(new Runnable() { // from class: com.google.android.flipendo.receiver.ReceiverHandoverDelegate$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                ReceiverHandoverDelegate.this.lambda$onReceive$0(context);
            }
        }, DELAY_TO_STARTING_SERVICE.getSeconds(), TimeUnit.SECONDS);
    }


    public /* synthetic */ void lambda$onReceive$0(Context context) {
        if (this.mWorkToDo.isDone() || this.mWorkToDo.isCancelled()) {
            Log.d("ReceiverDelegate", "Future already completed, not handing over.");
            finishReceiverAsync();
        } else {
            Log.d("ReceiverDelegate", "Future in progress, handing over to service.");
            FutureForegroundService.handOverFuture(context, this.mWorkToDo);
            finishReceiverAsync();
        }
    }


    public void finishReceiverAsync() {
        synchronized (this.mPendingResultLock) {
            try {
                BroadcastReceiver.PendingResult pendingResult = this.mPendingResult;
                if (pendingResult == null) {
                    return;
                }
                pendingResult.finish();
                this.mPendingResult = null;
            } catch (Throwable th) {
                throw th;
            }
        }
    }


    public void cancelScheduledFuture() {
        ScheduledFuture scheduledFuture = this.mScheduledFuture;
        if (scheduledFuture == null || scheduledFuture.isCancelled() || this.mScheduledFuture.isDone()) {
            return;
        }
        this.mScheduledFuture.cancel(true);
    }
}
