package com.google.android.flipendo.suspend;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.util.ArraySet;
import com.google.android.flipendo.utils.AllowedAppsUtils;
import com.google.android.flipendo.utils.DeviceConfigUtils;
import java.time.Duration;
import java.util.Iterator;
import java.util.function.Function;
import java.util.stream.Collectors;


public final class AllowedAppListManager {
    private static AllowedAppListManager sInstance;
    private final Context mContext;
    private final JobScheduler mJobScheduler;
    private final PackageManager mPackageManager;
    private final SharedPreferences mSharedPreferences;

    public static synchronized AllowedAppListManager getInstance(Context context) {
        AllowedAppListManager allowedAppListManager;
        try {
            allowedAppListManager = sInstance;
            if (allowedAppListManager == null) {
                allowedAppListManager = new AllowedAppListManager(context);
            }
            sInstance = allowedAppListManager;
        } catch (Throwable th) {
            throw th;
        }
        return allowedAppListManager;
    }

    private AllowedAppListManager(Context context) {
        this.mContext = context.getApplicationContext();
        this.mJobScheduler = (JobScheduler) context.getSystemService("jobscheduler");
        this.mPackageManager = context.getPackageManager();
        this.mSharedPreferences = getSharedPreferences(context);
    }

    public boolean isPackageAllowed(String str) {
        return this.mSharedPreferences.getBoolean(str, false);
    }

    public static SharedPreferences getSharedPreferences(Context context) {
        return context.createDeviceProtectedStorageContext().getSharedPreferences("allowed_app_list_preferences", 0);
    }

    public void scheduleCleaning() {
        this.mJobScheduler.schedule(new JobInfo.Builder(5000, new ComponentName(this.mContext, (Class<?>) AllowedAppListCleaningJobService.class)).setPeriodic(Duration.ofDays(1L).toMillis()).setRequiresCharging(true).build());
    }

    void removePackagesNotPresentOnDevice() {
        int workProfileUserId;
        ArraySet arraySet = new ArraySet();
        ArraySet installedAppsAsUser = getInstalledAppsAsUser(this.mPackageManager, 0);
        if (DeviceConfigUtils.isWorkProfileTabEnabled() && (workProfileUserId = AllowedAppsUtils.getWorkProfileUserId(this.mContext)) != -10000) {
            installedAppsAsUser.addAll(getInstalledAppsAsUser(AllowedAppsUtils.getContextAsUser(this.mContext, workProfileUserId).getPackageManager(), workProfileUserId));
        }
        for (String str : this.mSharedPreferences.getAll().keySet()) {
            if (!installedAppsAsUser.contains(str)) {
                arraySet.add(str);
            }
        }
        SharedPreferences.Editor editorEdit = this.mSharedPreferences.edit();
        Iterator it = arraySet.iterator();
        while (it.hasNext()) {
            editorEdit.remove((String) it.next());
        }
        editorEdit.apply();
    }

    public void setAllowedApp(String str, boolean z) {
        this.mSharedPreferences.edit().putBoolean(str, z).apply();
    }

    private static ArraySet getInstalledAppsAsUser(PackageManager packageManager, final int i) {
        return (ArraySet) packageManager.getInstalledApplications(0).stream().map(new Function() { // from class: com.google.android.flipendo.suspend.AllowedAppListManager$$ExternalSyntheticLambda0
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return AllowedAppListManager.getKey(i, ((ApplicationInfo) obj).packageName);
            }
        }).collect(Collectors.toCollection(new AllowedAppListManager$$ExternalSyntheticLambda1()));
    }


    public static String getKey(int i, String str) {
        if (i == 0) {
            return str;
        }
        return i + "|" + str;
    }
}
