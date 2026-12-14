package com.google.android.flipendo.appactivity;

import android.app.ActivityManager;
import android.content.Context;
import android.os.UserHandle;
import android.util.Log;
import com.google.android.flipendo.collectors.ImmutableCollectors;
import com.google.android.flipendo.utils.AllowedAppsUtils;
import com.google.common.base.Predicate;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


public final class AppActivityManager {
    private static AppActivityManager sSingleton;
    private final ActivityManager mActivityManager;
    private final Context mContext;
    private Map mUserToForegroundPackages;
    private Map mUserToRunningTasks;

    public static /* synthetic */ ActivityManager.RunningTaskInfo m213$r8$lambda$R6dtQ1WaG2S6NAw1ug0_GDWUr4(ActivityManager.RunningTaskInfo runningTaskInfo) {
        return runningTaskInfo;
    }

    public static synchronized AppActivityManager getInstance(Context context) {
        try {
            if (sSingleton == null) {
                sSingleton = new AppActivityManager(context.getApplicationContext());
            }
        } catch (Throwable th) {
            throw th;
        }
        return sSingleton;
    }

    private AppActivityManager(Context context) {
        this.mActivityManager = (ActivityManager) context.getSystemService(ActivityManager.class);
        this.mContext = context;
    }

    public boolean isPackageInForeground(String str) {
        return getForegroundPackages().contains(str);
    }

    public ImmutableSet getForegroundPackages() {
        return getForegroundPackages(UserHandle.myUserId());
    }

    public ImmutableSet getForegroundPackages(int i) {
        ImmutableSet immutableSetOf;
        boolean zIsWorkProfileTabEnable = AllowedAppsUtils.isWorkProfileTabEnable(this.mContext);
        if (this.mUserToForegroundPackages == null || !zIsWorkProfileTabEnable) {
            this.mUserToForegroundPackages = loadForegroundPackages();
        }
        if (!this.mUserToForegroundPackages.containsKey(Integer.valueOf(i))) {
            Log.d("AppActivityManager", "No packages with process in foreground for user " + i);
            return ImmutableSet.of();
        }
        ImmutableSet immutableSet = (ImmutableSet) this.mUserToForegroundPackages.get(Integer.valueOf(i));
        Log.d("AppActivityManager", "key = " + i + ", foregroundPackages = " + immutableSet);
        if (this.mUserToRunningTasks == null || !zIsWorkProfileTabEnable) {
            this.mUserToRunningTasks = loadRunningTasks();
        }
        ImmutableList immutableList = (ImmutableList) this.mUserToRunningTasks.get(Integer.valueOf(i));
        Log.d("AppActivityManager", "key = " + i + ", runningTasks = " + immutableList);
        if (immutableSet.contains("com.android.chrome")) {
            immutableSetOf = getPackagesWithOpenChromeCustomTabs(immutableList);
        } else {
            immutableSetOf = ImmutableSet.of();
        }
        return ImmutableSet.copyOf((Collection) Sets.filter(Sets.union(Sets.intersection(immutableSet, getPackagesWithVisibleActivities(immutableList)), immutableSetOf), new Predicate() { // from class: com.google.android.flipendo.appactivity.AppActivityManager$$ExternalSyntheticLambda0
            @Override // com.google.common.base.Predicate
            public final boolean apply(Object obj) {
                return AppActivityManager.$r8$lambda$347zsF9KPmCSZCSGkQgQ8WpD5iE((String) obj);
            }
        }));
    }

    public static /* synthetic */ boolean $r8$lambda$347zsF9KPmCSZCSGkQgQ8WpD5iE(String str) {
        return !"com.google.android.googlequicksearchbox".equals(str);
    }

    private Map loadForegroundPackages() {
        List<ActivityManager.RunningAppProcessInfo> runningAppProcesses = this.mActivityManager.getRunningAppProcesses();
        if (runningAppProcesses == null) {
            Log.w("AppActivityManager", "Couldn't get running processes");
            return ImmutableMap.of();
        }
        return (Map) runningAppProcesses.stream().filter(new java.util.function.Predicate() { // from class: com.google.android.flipendo.appactivity.AppActivityManager$$ExternalSyntheticLambda3
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return AppActivityManager.isForegroundPackagesImportant((ActivityManager.RunningAppProcessInfo) obj);
            }
        }).collect(Collectors.groupingBy(new Function() { // from class: com.google.android.flipendo.appactivity.AppActivityManager$$ExternalSyntheticLambda4
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return Integer.valueOf(UserHandle.getUserId(((ActivityManager.RunningAppProcessInfo) obj).uid));
            }
        }, Collectors.flatMapping(new Function() { // from class: com.google.android.flipendo.appactivity.AppActivityManager$$ExternalSyntheticLambda5
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return Arrays.stream(((ActivityManager.RunningAppProcessInfo) obj).pkgList);
            }
        }, ImmutableCollectors.toImmutableSet())));
    }

    private Map loadRunningTasks() {
        List<ActivityManager.RunningTaskInfo> runningTasks = this.mActivityManager.getRunningTasks(10);
        if (runningTasks == null || runningTasks.isEmpty()) {
            Log.w("AppActivityManager", "Couldn't get running tasks");
            return ImmutableMap.of();
        }
        return (Map) runningTasks.stream().collect(Collectors.groupingBy(new Function() { // from class: com.google.android.flipendo.appactivity.AppActivityManager$$ExternalSyntheticLambda9
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return Integer.valueOf(AppActivityManager.getUserId((ActivityManager.RunningTaskInfo) obj));
            }
        }, Collectors.mapping(new Function() { // from class: com.google.android.flipendo.appactivity.AppActivityManager$$ExternalSyntheticLambda10
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return AppActivityManager.m213$r8$lambda$R6dtQ1WaG2S6NAw1ug0_GDWUr4((ActivityManager.RunningTaskInfo) obj);
            }
        }, ImmutableCollectors.toImmutableList())));
    }

    private ImmutableSet getPackagesWithVisibleActivities(List list) {
        if (list == null) {
            Log.d("AppActivityManager", "Couldn't get running tasks");
            return ImmutableSet.of();
        }
        return (ImmutableSet) list.stream().filter(new java.util.function.Predicate() { // from class: com.google.android.flipendo.appactivity.AppActivityManager$$ExternalSyntheticLambda1
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return AppActivityManager.m214$r8$lambda$f5CvvrReIGsBIXflJsYuIcOGiA((ActivityManager.RunningTaskInfo) obj);
            }
        }).map(new Function() { // from class: com.google.android.flipendo.appactivity.AppActivityManager$$ExternalSyntheticLambda2
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return AppActivityManager.$r8$lambda$iqFmnPQ6p2KGmbNVaVR9vl0EL2Q((ActivityManager.RunningTaskInfo) obj);
            }
        }).collect(ImmutableCollectors.toImmutableSet());
    }

    public static /* synthetic */ boolean m214$r8$lambda$f5CvvrReIGsBIXflJsYuIcOGiA(ActivityManager.RunningTaskInfo runningTaskInfo) {
        return runningTaskInfo.topActivity != null;
    }

    public static /* synthetic */ String $r8$lambda$iqFmnPQ6p2KGmbNVaVR9vl0EL2Q(ActivityManager.RunningTaskInfo runningTaskInfo) {
        String packageName = runningTaskInfo.topActivity.getPackageName();
        Log.v("AppActivityManager", packageName + " has a topActivity in a recent task");
        return packageName;
    }

    private ImmutableSet getPackagesWithOpenChromeCustomTabs(List list) {
        if (list == null) {
            Log.d("AppActivityManager", "Couldn't get running tasks");
            return ImmutableSet.of();
        }
        return (ImmutableSet) list.stream().filter(new java.util.function.Predicate() { // from class: com.google.android.flipendo.appactivity.AppActivityManager$$ExternalSyntheticLambda6
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return "org.chromium.chrome.browser.customtabs.CustomTabActivity".equals(((ActivityManager.RunningTaskInfo) obj).topActivity.getClassName());
            }
        }).filter(new java.util.function.Predicate() { // from class: com.google.android.flipendo.appactivity.AppActivityManager$$ExternalSyntheticLambda7
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return AppActivityManager.$r8$lambda$IIfK_gbBfeTKrLqh4d6CddK7av0((ActivityManager.RunningTaskInfo) obj);
            }
        }).map(new Function() { // from class: com.google.android.flipendo.appactivity.AppActivityManager$$ExternalSyntheticLambda8
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return AppActivityManager.$r8$lambda$h02Es4NHrCpz9G3PwmDSMXj3lyI((ActivityManager.RunningTaskInfo) obj);
            }
        }).collect(ImmutableCollectors.toImmutableSet());
    }

    public static /* synthetic */ boolean $r8$lambda$IIfK_gbBfeTKrLqh4d6CddK7av0(ActivityManager.RunningTaskInfo runningTaskInfo) {
        return runningTaskInfo.baseActivity != null;
    }

    public static /* synthetic */ String $r8$lambda$h02Es4NHrCpz9G3PwmDSMXj3lyI(ActivityManager.RunningTaskInfo runningTaskInfo) {
        String packageName = runningTaskInfo.baseActivity.getPackageName();
        Log.v("AppActivityManager", packageName + " started a recent task with a Chrome Custom Tab topActivity");
        return packageName;
    }

    public void killBackgroundProcesses(String str) {
        this.mActivityManager.killBackgroundProcesses(str);
    }

    public void resetForegroundPackagesMaps() {
        this.mUserToForegroundPackages = null;
        this.mUserToRunningTasks = null;
    }


    public static boolean isForegroundPackagesImportant(ActivityManager.RunningAppProcessInfo runningAppProcessInfo) {
        int i;
        return (runningAppProcessInfo.importance != 100 || (i = runningAppProcessInfo.importanceReasonCode) == 1 || i == 2) ? false : true;
    }

    private static int getUserId(ActivityManager.RunningTaskInfo runningTaskInfo) {
        return runningTaskInfo.userId;
    }
}
