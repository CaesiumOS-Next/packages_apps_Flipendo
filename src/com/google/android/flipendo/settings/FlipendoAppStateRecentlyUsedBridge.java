package com.google.android.flipendo.settings;

import android.app.usage.IUsageStatsManager;
import android.app.usage.UsageEvents;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.UserHandle;
import android.util.ArrayMap;
import android.util.ArraySet;
import android.util.Log;
import androidx.preference.Preference;
import com.android.settingslib.Utils;
import com.android.settingslib.applications.ApplicationsState;
import com.google.android.flipendo.R;
import com.google.android.flipendo.logging.WestworldLogger;
import com.google.android.flipendo.suspend.AllowedAppListManager;
import com.google.android.flipendo.suspend.AppListFetcher;
import com.google.android.flipendo.suspend.SuspensionManager;
import com.google.android.flipendo.utils.AllowedAppsUtils;
import com.google.android.flipendo.utils.BatteryUsageData;
import com.google.android.flipendo.utils.BatteryUsageUtils;
import com.google.common.collect.ImmutableList;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.TemporalAmount;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;


class FlipendoAppStateRecentlyUsedBridge extends FlipendoAppStateBaseBridge {
    private final Context mContext;
    private final ImmutableList mExemptionPackages;
    List mInjectBatteryUsageData;
    Map mInjectUnsuspendablePackages;
    private final boolean mIsWorkProfileTab;
    boolean mRefreshSuspendState;
    private final SharedPreferences mSharedPreferences;
    private final Map mUnsuspendable;
    IUsageStatsManager mUsageStatsManager;
    final List mUserIds;
    private final Map mUserToContextMap;
    private final SharedPreferences mWorkProfileSharedPreferences;
    private final String mWorkProfileSharedPreferencesKey;
    private static final Duration APP_LAUNCH_TIME_THRESHOLD = Duration.ofMillis(250);
    static final ApplicationsState.AppFilter FILTER_APP_LAUNCH_COUNTS = new ApplicationsState.AppFilter() { // from class: com.google.android.flipendo.settings.FlipendoAppStateRecentlyUsedBridge.1
        @Override // com.android.settingslib.applications.ApplicationsState.AppFilter
        public void init() {
        }

        @Override // com.android.settingslib.applications.ApplicationsState.AppFilter
        public boolean filterApp(ApplicationsState.AppEntry appEntry) {
            RecentlyUsedState recentlyUsedState = FlipendoAppStateRecentlyUsedBridge.getRecentlyUsedState(appEntry);
            return recentlyUsedState != null && recentlyUsedState.mLaunchCount >= 0;
        }
    };
    static final ApplicationsState.AppFilter FILTER_APP_BATTERY_USAGE = new ApplicationsState.AppFilter() { // from class: com.google.android.flipendo.settings.FlipendoAppStateRecentlyUsedBridge.2
        @Override // com.android.settingslib.applications.ApplicationsState.AppFilter
        public void init() {
        }

        @Override // com.android.settingslib.applications.ApplicationsState.AppFilter
        public boolean filterApp(ApplicationsState.AppEntry appEntry) {
            RecentlyUsedState recentlyUsedState = FlipendoAppStateRecentlyUsedBridge.getRecentlyUsedState(appEntry);
            return recentlyUsedState != null && recentlyUsedState.mBatteryUsage >= 0.0d;
        }
    };
    static final Comparator LAUNCH_COUNTS_COMPARATOR = new Comparator() { // from class: com.google.android.flipendo.settings.FlipendoAppStateRecentlyUsedBridge$$ExternalSyntheticLambda2
        @Override // java.util.Comparator
        public final int compare(Object obj, Object obj2) {
            return FlipendoAppStateRecentlyUsedBridge.$r8$lambda$rdVHsVZGBZqS7da7KrbR22h3DlI((ApplicationsState.AppEntry) obj, (ApplicationsState.AppEntry) obj2);
        }
    };
    static final Comparator BATTERY_USAGE_COMPARATOR = new Comparator() { // from class: com.google.android.flipendo.settings.FlipendoAppStateRecentlyUsedBridge$$ExternalSyntheticLambda3
        @Override // java.util.Comparator
        public final int compare(Object obj, Object obj2) {
            return FlipendoAppStateRecentlyUsedBridge.$r8$lambda$XsSKC8wnqIEDP9tIr89egsi6IxE((ApplicationsState.AppEntry) obj, (ApplicationsState.AppEntry) obj2);
        }
    };

    FlipendoAppStateRecentlyUsedBridge(Context context, ApplicationsState applicationsState, FlipendoAppStateBaseBridge.Callback callback, boolean z) {
        int workProfileUserId;
        super(applicationsState, callback);
        this.mUnsuspendable = new ArrayMap();
        this.mUserToContextMap = new ArrayMap();
        ArrayList arrayList = new ArrayList();
        this.mUserIds = arrayList;
        this.mInjectUnsuspendablePackages = null;
        this.mInjectBatteryUsageData = null;
        this.mRefreshSuspendState = true;
        this.mContext = context;
        this.mUsageStatsManager = IUsageStatsManager.Stub.asInterface(ServiceManager.getService("usagestats"));
        arrayList.add(Integer.valueOf(context.getUserId()));
        this.mSharedPreferences = AllowedAppListManager.getSharedPreferences(context);
        this.mExemptionPackages = AppListFetcher.getInstance(context).getRequiredAppsList();
        this.mWorkProfileSharedPreferences = SettingsController.getSharedPreferences(context);
        this.mWorkProfileSharedPreferencesKey = context.getString(R.string.work_profile_key);
        this.mIsWorkProfileTab = z;
        Log.d("EBSRecentlyUsedBridge", "mIsWorkProfileTab = " + z);
        if (!z || (workProfileUserId = AllowedAppsUtils.getWorkProfileUserId(context)) == -10000) {
            return;
        }
        arrayList.add(Integer.valueOf(workProfileUserId));
    }

    @Override // com.google.android.flipendo.settings.FlipendoAppStateBaseBridge
    void pause() {
        super.pause();
        this.mUserToContextMap.clear();
    }

    @Override // com.google.android.flipendo.settings.FlipendoAppStateBaseBridge
    protected void loadAllExtraInfo() {
        if (this.mAppSession == null) {
            Log.d("EBSRecentlyUsedBridge", "loadAllExtraInfo fail, mAppSession is null");
            return;
        }
        Log.d("EBSRecentlyUsedBridge", "loadAllExtraInfo...");
        final Map usageEvents = getUsageEvents(this.mUserIds, null);
        ArrayList allApps = this.mAppSession.getAllApps();
        this.mUnsuspendable.clear();
        for (Integer num : this.mUserIds) {
            int iIntValue = num.intValue();
            ArraySet arraySet = new ArraySet();
            arraySet.addAll(getExemptionPackages(iIntValue));
            arraySet.addAll(queryForUnsuspendablePackages(allApps, iIntValue));
            this.mUnsuspendable.put(num, arraySet);
        }
        allApps.stream().filter(new Predicate() { // from class: com.google.android.flipendo.settings.FlipendoAppStateRecentlyUsedBridge$$ExternalSyntheticLambda5
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return FlipendoAppStateRecentlyUsedBridge.this.lambda$loadAllExtraInfo$0((ApplicationsState.AppEntry) obj);
            }
        }).forEach(new Consumer() { // from class: com.google.android.flipendo.settings.FlipendoAppStateRecentlyUsedBridge$$ExternalSyntheticLambda6
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                FlipendoAppStateRecentlyUsedBridge.this.lambda$loadAllExtraInfo$1(usageEvents, (ApplicationsState.AppEntry) obj);
            }
        });
    }


    public /* synthetic */ boolean lambda$loadAllExtraInfo$0(ApplicationsState.AppEntry appEntry) {
        return !isSystemAppWithoutLauncherIntent(appEntry.info);
    }

    @Override // com.google.android.flipendo.settings.FlipendoAppStateBaseBridge
    protected void updateExtraInfo(ApplicationsState.AppEntry appEntry, String str, int i) {
        Log.d("EBSRecentlyUsedBridge", "updateExtraInfo...");
        lambda$loadAllExtraInfo$1(appEntry, getUsageEvents(new ArrayList(List.of(Integer.valueOf(UserHandle.getUserId(appEntry.info.uid)))), appEntry.info.packageName));
    }

    public void lambda$loadAllExtraInfo$1(ApplicationsState.AppEntry appEntry, Map map) {
        int userId = UserHandle.getUserId(appEntry.info.uid);
        RecentlyUsedState recentlyUsedState = (RecentlyUsedState) map.get(getKey(userId, appEntry.info.packageName));
        if (recentlyUsedState == null) {
            recentlyUsedState = new RecentlyUsedState();
        }
        Set set = (Set) this.mUnsuspendable.get(Integer.valueOf(userId));
        if (set != null && set.contains(appEntry.info.packageName)) {
            recentlyUsedState.mIsSystemApp = true;
            recentlyUsedState.mIsChecked = true;
        }
        appEntry.extraInfo = recentlyUsedState;
    }

    Map getUsageEvents(List list, String str) {
        UsageEvents usageEventsQueryEventsForUser;
        UsageEvents.Event event;
        long j;
        long jCurrentTimeMillis = System.currentTimeMillis();
        long j2 = jCurrentTimeMillis - 86400000;
        final ArrayMap arrayMap = new ArrayMap();
        List allBatteryUsageData = this.mInjectBatteryUsageData;
        if (allBatteryUsageData == null) {
            allBatteryUsageData = BatteryUsageUtils.getAllBatteryUsageData(this.mContext);
        }
        List list2 = allBatteryUsageData;
        Log.d("EBSRecentlyUsedBridge", "getUsageEvents...UserIds size = " + list.size());
        Iterator it = list.iterator();
        while (it.hasNext()) {
            final int iIntValue = ((Integer) it.next()).intValue();
            IUsageStatsManager iUsageStatsManager = this.mUsageStatsManager;
            if (str == null) {
                try {
                    usageEventsQueryEventsForUser = iUsageStatsManager.queryEventsForUser(j2, jCurrentTimeMillis, iIntValue, this.mContext.getPackageName());
                } catch (RemoteException e) {
                    Log.e("EBSRecentlyUsedBridge", "Error fetching usage events: ", e);
                    usageEventsQueryEventsForUser = null;
                }
            } else {
                usageEventsQueryEventsForUser = iUsageStatsManager.queryEventsForPackageForUser(j2, jCurrentTimeMillis, iIntValue, str, this.mContext.getPackageName());
            }
            if (usageEventsQueryEventsForUser != null) {
                UsageEvents.Event event2 = new UsageEvents.Event();
                while (usageEventsQueryEventsForUser.hasNextEvent()) {
                    usageEventsQueryEventsForUser.getNextEvent(event2);
                    String key = getKey(iIntValue, getEffectivePackageName(event2));
                    RecentlyUsedState recentlyUsedState = (RecentlyUsedState) arrayMap.get(key);
                    if (recentlyUsedState == null) {
                        recentlyUsedState = new RecentlyUsedState();
                        arrayMap.put(key, recentlyUsedState);
                    }
                    if (event2.getEventType() == 1) {
                        if (event2.getTimeStamp() > recentlyUsedState.mLastForeground) {
                            recentlyUsedState.mLastForeground = event2.getTimeStamp();
                        }
                        if (Instant.ofEpochMilli(recentlyUsedState.mLastForeground).isAfter(Instant.ofEpochMilli(recentlyUsedState.mLastBackground).plus((TemporalAmount) APP_LAUNCH_TIME_THRESHOLD))) {
                            recentlyUsedState.mLaunchCount++;
                        }
                    }
                    if (event2.getEventType() == 23) {
                        event = event2;
                        j = j2;
                        if (event2.getTimeStamp() > recentlyUsedState.mLastBackground) {
                            recentlyUsedState.mLastBackground = event.getTimeStamp();
                        }
                    } else {
                        event = event2;
                        j = j2;
                    }
                    event2 = event;
                    j2 = j;
                }
                long j3 = j2;
                if (list2 != null && !list2.isEmpty()) {
                    list2.stream().filter(new Predicate() { // from class: com.google.android.flipendo.settings.FlipendoAppStateRecentlyUsedBridge$$ExternalSyntheticLambda0
                        @Override // java.util.function.Predicate
                        public final boolean test(Object obj) {
                            return FlipendoAppStateRecentlyUsedBridge.$r8$lambda$Ppiv9uXZZOQMijZiQfo212BgYsg(iIntValue, (BatteryUsageData) obj);
                        }
                    }).forEach(new Consumer() { // from class: com.google.android.flipendo.settings.FlipendoAppStateRecentlyUsedBridge$$ExternalSyntheticLambda1
                        @Override // java.util.function.Consumer
                        public final void accept(Object obj) {
                            FlipendoAppStateRecentlyUsedBridge.this.lambda$getUsageEvents$3(arrayMap, iIntValue, (BatteryUsageData) obj);
                        }
                    });
                }
                j2 = j3;
            }
        }
        Log.d("EBSRecentlyUsedBridge", "UsageEvents size: " + arrayMap.size());
        return arrayMap;
    }

    public static /* synthetic */ boolean $r8$lambda$Ppiv9uXZZOQMijZiQfo212BgYsg(int i, BatteryUsageData batteryUsageData) {
        return batteryUsageData.mUserId == ((long) i);
    }

    public void lambda$getUsageEvents$3(Map map, BatteryUsageData batteryUsageData, int i) {
        String key = getKey(i, batteryUsageData.mPackageName);
        RecentlyUsedState recentlyUsedState = (RecentlyUsedState) map.get(key);
        if (recentlyUsedState == null) {
            recentlyUsedState = new RecentlyUsedState();
            map.put(key, recentlyUsedState);
        }
        recentlyUsedState.mBatteryUsage = batteryUsageData.mUsagePercentage;
        recentlyUsedState.mForegroundUsage = batteryUsageData.mForegroundUsageTimeInMs;
        recentlyUsedState.mBackgroundUsage = batteryUsageData.mBackgroundUsageTimeInMs;
    }

    private String getKey(int i, String str) {
        return i + "|" + str;
    }

    private String getEffectivePackageName(UsageEvents.Event event) {
        if (event.getTaskRootPackageName() == null) {
            return event.getPackageName();
        }
        return event.getTaskRootPackageName();
    }

    private boolean isSystemAppWithoutLauncherIntent(ApplicationInfo applicationInfo) {
        return (applicationInfo.flags & 1) != 0 && getContextAsUser(UserHandle.getUserId(applicationInfo.uid)).getPackageManager().queryIntentActivities(new Intent("android.intent.action.MAIN").setPackage(applicationInfo.packageName).addCategory("android.intent.category.LAUNCHER"), PackageManager.ResolveInfoFlags.of(269221888L)).isEmpty();
    }

    private List getExemptionPackages(int i) {
        if (i == UserHandle.myUserId()) {
            return this.mExemptionPackages;
        }
        return ImmutableList.of();
    }

    private List queryForUnsuspendablePackages(List list, final int i) {
        final List exemptionPackages = getExemptionPackages(i);
        String[] strArr = (String[]) list.stream().filter(new Predicate() { // from class: com.google.android.flipendo.settings.FlipendoAppStateRecentlyUsedBridge$$ExternalSyntheticLambda7
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return FlipendoAppStateRecentlyUsedBridge.$r8$lambda$AIXXHxAq1T741Vx_yunujvWCE7g(i, (ApplicationsState.AppEntry) obj);
            }
        }).map(new Function() { // from class: com.google.android.flipendo.settings.FlipendoAppStateRecentlyUsedBridge$$ExternalSyntheticLambda8
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((ApplicationsState.AppEntry) obj).info.packageName;
            }
        }).filter(new Predicate() { // from class: com.google.android.flipendo.settings.FlipendoAppStateRecentlyUsedBridge$$ExternalSyntheticLambda9
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return FlipendoAppStateRecentlyUsedBridge.m230$r8$lambda$fxOJ5lZBBdoC3rUsPpTvJpoPqU(exemptionPackages, (String) obj);
            }
        }).toArray(new IntFunction() { // from class: com.google.android.flipendo.settings.FlipendoAppStateRecentlyUsedBridge$$ExternalSyntheticLambda10
            @Override // java.util.function.IntFunction
            public final Object apply(int i2) {
                return FlipendoAppStateRecentlyUsedBridge.$r8$lambda$V90bNnv0XhAqnthiCeiVk_hE8IA(i2);
            }
        });
        ArrayList arrayList = new ArrayList();
        Context contextAsUser = AllowedAppsUtils.getContextAsUser(this.mContext, i);
        Map map = this.mInjectUnsuspendablePackages;
        String[] unsuspendablePackages = map == null ? null : (String[]) map.get(Integer.valueOf(i));
        if (unsuspendablePackages == null) {
            unsuspendablePackages = contextAsUser.getPackageManager().getUnsuspendablePackages(strArr);
        }
        Collections.addAll(arrayList, unsuspendablePackages);
        return arrayList;
    }

    public static /* synthetic */ boolean $r8$lambda$AIXXHxAq1T741Vx_yunujvWCE7g(int i, ApplicationsState.AppEntry appEntry) {
        return UserHandle.getUserId(appEntry.info.uid) == i;
    }

    public static /* synthetic */ boolean m230$r8$lambda$fxOJ5lZBBdoC3rUsPpTvJpoPqU(List list, String str) {
        return !list.contains(str);
    }

    public static /* synthetic */ String[] $r8$lambda$V90bNnv0XhAqnthiCeiVk_hE8IA(int i) {
        return new String[i];
    }


    public /* synthetic */ boolean lambda$getOnPreferenceClickListener$8(ApplicationsState.AppEntry appEntry, AllowedListAppPreference allowedListAppPreference, int i, Preference preference) {
        return updateStateAndSharedPreference(appEntry, allowedListAppPreference, i);
    }

    Preference.OnPreferenceClickListener getOnPreferenceClickListener(final ApplicationsState.AppEntry appEntry, final AllowedListAppPreference allowedListAppPreference, final int i) {
        if (appEntry != null) {
            return new Preference.OnPreferenceClickListener() { // from class: com.google.android.flipendo.settings.FlipendoAppStateRecentlyUsedBridge$$ExternalSyntheticLambda4
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return FlipendoAppStateRecentlyUsedBridge.this.lambda$getOnPreferenceClickListener$8(appEntry, allowedListAppPreference, i, preference);
                }
            };
        }
        return null;
    }

    private boolean updateStateAndSharedPreference(ApplicationsState.AppEntry appEntry, AllowedListAppPreference allowedListAppPreference, int i) {
        RecentlyUsedState recentlyUsedState = getRecentlyUsedState(appEntry);
        if (recentlyUsedState == null) {
            Log.e("EBSRecentlyUsedBridge", "Click on an invalid column");
            return false;
        }
        boolean z = recentlyUsedState.mIsChecked;
        boolean z2 = !z;
        recentlyUsedState.mIsChecked = z2;
        if (recentlyUsedState.mIsWorkProfile) {
            WestworldLogger.logWorkProfilePreferenceChange(z);
            this.mWorkProfileSharedPreferences.edit().putBoolean(this.mWorkProfileSharedPreferencesKey, recentlyUsedState.mIsChecked).apply();
        } else {
            WestworldLogger.logFlipendoEssentialAppsChange(z2, appEntry.info.packageName, this.mContext, i);
            this.mSharedPreferences.edit().putBoolean(getKey(appEntry), recentlyUsedState.mIsChecked).apply();
        }
        this.mCallback.onListItemClicked(appEntry, recentlyUsedState.mIsChecked);
        if (this.mRefreshSuspendState && !recentlyUsedState.mIsWorkProfile) {
            boolean z3 = recentlyUsedState.mIsChecked;
            Context context = this.mContext;
            if (z3) {
                SuspensionManager.getInstance(context).unsuspend(getKey(appEntry));
            } else {
                SuspensionManager.getInstance(context).suspendWithoutAllowListCheck(getKey(appEntry));
            }
        }
        return true;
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

    boolean isWorkProfile(ApplicationsState.AppEntry appEntry) {
        RecentlyUsedState recentlyUsedState = getRecentlyUsedState(appEntry);
        return recentlyUsedState != null && recentlyUsedState.mIsWorkProfile;
    }

    Drawable getCheckedIcon(boolean z) {
        Context context = this.mContext;
        if (z) {
            return context.getDrawable(R.drawable.ic_cancel);
        }
        return context.getDrawable(R.drawable.ic_add);
    }

    boolean isSystemApp(ApplicationsState.AppEntry appEntry) {
        RecentlyUsedState recentlyUsedState = getRecentlyUsedState(appEntry);
        return recentlyUsedState != null && recentlyUsedState.mIsSystemApp;
    }

    boolean isChecked(ApplicationsState.AppEntry appEntry) {
        RecentlyUsedState recentlyUsedState = getRecentlyUsedState(appEntry);
        if (recentlyUsedState == null) {
            return false;
        }
        if (recentlyUsedState.mIsWorkProfile) {
            recentlyUsedState.mIsChecked = this.mWorkProfileSharedPreferences.getBoolean(this.mWorkProfileSharedPreferencesKey, false);
        } else {
            recentlyUsedState.mIsChecked = recentlyUsedState.mIsSystemApp || this.mSharedPreferences.getBoolean(getKey(appEntry), false);
        }
        return recentlyUsedState.mIsChecked;
    }

    static RecentlyUsedState getRecentlyUsedState(ApplicationsState.AppEntry appEntry) {
        if (appEntry == null) {
            return null;
        }
        return (RecentlyUsedState) appEntry.extraInfo;
    }

    final String getBatteryUsage(ApplicationsState.AppEntry appEntry) {
        RecentlyUsedState recentlyUsedState = getRecentlyUsedState(appEntry);
        return Utils.formatPercentage(recentlyUsedState == null ? 0.0d : recentlyUsedState.mBatteryUsage, true);
    }

    private String getKey(ApplicationsState.AppEntry appEntry) {
        if (this.mIsWorkProfileTab) {
            return getKey(UserHandle.getUserId(appEntry.info.uid), appEntry.info.packageName);
        }
        return appEntry.info.packageName;
    }

    public static /* synthetic */ int $r8$lambda$rdVHsVZGBZqS7da7KrbR22h3DlI(ApplicationsState.AppEntry appEntry, ApplicationsState.AppEntry appEntry2) {
        RecentlyUsedState recentlyUsedState = getRecentlyUsedState(appEntry);
        RecentlyUsedState recentlyUsedState2 = getRecentlyUsedState(appEntry2);
        if (recentlyUsedState == null && recentlyUsedState2 != null) {
            return -1;
        }
        if (recentlyUsedState != null && recentlyUsedState2 == null) {
            return 1;
        }
        if (recentlyUsedState != null && recentlyUsedState2 != null) {
            int i = recentlyUsedState.mLaunchCount;
            int i2 = recentlyUsedState2.mLaunchCount;
            if (i < i2) {
                return 1;
            }
            if (i > i2) {
                return -1;
            }
        }
        return ApplicationsState.ALPHA_COMPARATOR.compare(appEntry, appEntry2);
    }

    public static /* synthetic */ int $r8$lambda$XsSKC8wnqIEDP9tIr89egsi6IxE(ApplicationsState.AppEntry appEntry, ApplicationsState.AppEntry appEntry2) {
        RecentlyUsedState recentlyUsedState = getRecentlyUsedState(appEntry);
        RecentlyUsedState recentlyUsedState2 = getRecentlyUsedState(appEntry2);
        if (recentlyUsedState == null && recentlyUsedState2 != null) {
            return -1;
        }
        if (recentlyUsedState != null && recentlyUsedState2 == null) {
            return 1;
        }
        if (recentlyUsedState != null && recentlyUsedState2 != null) {
            double d = recentlyUsedState.mBatteryUsage;
            double d2 = recentlyUsedState2.mBatteryUsage;
            if (d < d2) {
                return 1;
            }
            if (d > d2) {
                return -1;
            }
        }
        return ApplicationsState.ALPHA_COMPARATOR.compare(appEntry, appEntry2);
    }

    final class RecentlyUsedState {
        boolean mIsChecked;
        boolean mIsSystemApp;
        boolean mIsWorkProfile;
        long mLastForeground = 0;
        long mLastBackground = 0;
        int mLaunchCount = 0;
        long mForegroundUsage = 0;
        long mBackgroundUsage = 0;
        double mBatteryUsage = 0.0d;

        RecentlyUsedState() {
        }
    }
}
