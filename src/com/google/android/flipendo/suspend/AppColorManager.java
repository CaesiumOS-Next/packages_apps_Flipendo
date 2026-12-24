package com.google.android.flipendo.suspend;

import android.content.Context;
import android.hardware.display.ColorDisplayManager;
import android.os.Handler;
import android.util.Log;
import com.google.android.flipendo.utils.DeviceConfigUtils;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;


public final class AppColorManager {
    private static AppColorManager sSingleton;
    private ColorDisplayManager mColorDisplayManager;
    private Set mGrayscaleApps = new HashSet();
    private final Handler mHandler;

    public static synchronized AppColorManager getInstance(Context context) {
        try {
            if (sSingleton == null) {
                sSingleton = new AppColorManager(context.getApplicationContext());
            }
        } catch (Throwable th) {
            throw th;
        }
        return sSingleton;
    }

    private AppColorManager(Context context) {
        try {
            ColorDisplayManager colorDisplayManager = (ColorDisplayManager) context.getSystemService(ColorDisplayManager.class);
            this.mColorDisplayManager = colorDisplayManager;
            if (colorDisplayManager == null) {
                Log.w("AppColorManager", "ColorDisplayManager does not exist");
            }
        } catch (RuntimeException e) {
            Log.w("AppColorManager", "Could not get ColorDisplayManager", e);
        }
        this.mHandler = new Handler(context.getMainLooper());
    }

    public void setAppGrayscale(String str) {
        if (this.mColorDisplayManager == null) {
            Log.i("AppColorManager", "Not setting grayscale; ColorDisplayManager does not exist");
            return;
        }
        if (!DeviceConfigUtils.getIsGrayscaleEnabled()) {
            Log.i("AppColorManager", "Not setting grayscale on app; grayscale mode disabled");
            return;
        }
        Log.v("AppColorManager", "Setting grayscale for app " + str);
        this.mColorDisplayManager.setAppSaturationLevel(str, 0);
        this.mGrayscaleApps.add(str);
    }

    void unsetAppGrayscale(String str) {
        unsetAppGrayscale(str, 0);
    }

    void unsetAppGrayscaleForSuspend(String str) {
        unsetAppGrayscale(str, 2000);
    }

    private void unsetAppGrayscale(final String str, int i) {
        if (this.mColorDisplayManager == null) {
            Log.i("AppColorManager", "Not setting grayscale; ColorDisplayManager does not exist");
            return;
        }
        Log.i("AppColorManager", "Clearing grayscale for app " + str);
        this.mGrayscaleApps.remove(str);
        this.mHandler.postDelayed(new Runnable() { // from class: com.google.android.flipendo.suspend.AppColorManager$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                AppColorManager.this.lambda$unsetAppGrayscale$0(str);
            }
        }, (long) i);
    }


    public /* synthetic */ void lambda$unsetAppGrayscale$0(String str) {
        if (!this.mGrayscaleApps.contains(str)) {
            Log.i("AppColorManager", "Clearing grayscale for app " + str + " - in handler");
            this.mColorDisplayManager.setAppSaturationLevel(str, 100);
            return;
        }
        Log.i("AppColorManager", "Grayscale re-set for app " + str + " - not clearing grayscale");
    }

    public void unsetAllAppGrayscale() {
        UnmodifiableIterator it = ImmutableSet.copyOf((Collection) this.mGrayscaleApps).iterator();
        while (it.hasNext()) {
            unsetAppGrayscale((String) it.next());
        }
    }

    public boolean isAppGrayscale(String str) {
        return this.mGrayscaleApps.contains(str);
    }
}
