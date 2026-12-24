package com.google.android.flipendo.settings;

import android.content.pm.ApplicationInfo;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.android.settingslib.applications.ApplicationsState;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.function.Predicate;

abstract class FlipendoAppStateBaseBridge implements ApplicationsState.Callbacks {
    protected final ApplicationsState.Session mAppSession;
    protected final ApplicationsState mAppState;
    protected final Callback mCallback;
    protected final BackgroundHandler mHandler;
    protected final MainHandler mMainHandler;

    public interface Callback {
        void onExtraInfoUpdated();

        void onListItemClicked(ApplicationsState.AppEntry appEntry, boolean z);
    }

    protected abstract void loadAllExtraInfo();

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onAllSizesComputed() {
    }

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onLauncherInfoChanged() {
    }

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onPackageIconChanged() {
    }

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onPackageSizeChanged(String str) {
    }

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onRebuildComplete(ArrayList arrayList) {
    }

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onRunningStateChanged(boolean z) {
    }

    protected abstract void updateExtraInfo(ApplicationsState.AppEntry appEntry, String str, int i);

    FlipendoAppStateBaseBridge(ApplicationsState applicationsState, Callback callback) {
        Looper mainLooper;
        this.mMainHandler = new MainHandler(Looper.getMainLooper());
        this.mAppState = applicationsState;
        this.mAppSession = applicationsState != null ? applicationsState.newSession(this) : null;
        this.mCallback = callback;
        if (applicationsState != null) {
            mainLooper = applicationsState.getBackgroundLooper();
        } else {
            mainLooper = Looper.getMainLooper();
        }
        this.mHandler = new BackgroundHandler(mainLooper);
    }

    void resume() {
        ApplicationsState.Session session = this.mAppSession;
        if (session != null) {
            session.onResume();
        }
    }

    void pause() {
        ApplicationsState.Session session = this.mAppSession;
        if (session != null) {
            session.onPause();
        }
    }

    void release() {
        ApplicationsState.Session session = this.mAppSession;
        if (session != null) {
            session.onDestroy();
        }
    }

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onPackageListChanged() {
        this.mHandler.sendEmptyMessage(1);
    }

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onLoadEntriesCompleted() {
        this.mHandler.sendEmptyMessage(1);
    }

    final class MainHandler extends Handler {
        private MainHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.what != 1) {
                return;
            }
            FlipendoAppStateBaseBridge.this.mCallback.onExtraInfoUpdated();
        }
    }

    final class BackgroundHandler extends Handler {
        private BackgroundHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 1) {
                FlipendoAppStateBaseBridge.this.loadAllExtraInfo();
                FlipendoAppStateBaseBridge.this.mMainHandler.sendEmptyMessage(1);
            } else {
                if (i != 2) {
                    return;
                }
                final String str = (String) message.obj;
                final int i2 = message.arg1;
                FlipendoAppStateBaseBridge.this.mAppSession.getAllApps().stream().filter(obj -> {
                    ApplicationInfo info = ((ApplicationsState.AppEntry) obj).info;
                    return info.uid == i2 && str.equals(info.packageName);
                }).forEach(objValue -> FlipendoAppStateBaseBridge.this.updateExtraInfo((ApplicationsState.AppEntry) objValue, str, i2));
                FlipendoAppStateBaseBridge.this.mMainHandler.sendEmptyMessage(1);
            }
        }
    }
}
