package com.google.android.flipendo.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.android.settingslib.applications.ApplicationsState;
import com.android.settingslib.utils.ThreadUtils;
import com.android.settingslib.widget.SettingsBasePreferenceFragment;
import com.android.settingslib.widget.SettingsSpinnerAdapter;
import com.android.settingslib.widget.SettingsSpinnerPreference;
import com.android.settingslib.widget.SettingsThemeHelper;
import com.google.android.flipendo.R;
import com.google.android.flipendo.utils.DeviceConfigUtils;
import com.google.android.flipendo.workprofile.WorkProfileManagerImpl;
import com.google.android.setupdesign.GlifPreferenceLayout;
import java.util.ArrayList;
import java.util.Comparator;


public class AllowedAppListFragment extends SettingsBasePreferenceFragment implements ApplicationsState.Callbacks, FlipendoAppStateBaseBridge.Callback, AdapterView.OnItemSelectedListener {
    private AllowedListController mAllowedListController;
    private ApplicationsState mApplicationsState;
    private Context mContext;
    private FlipendoAppStateBaseBridge mExtraInfoBridge;
    private boolean mIsBridgeCallbackReceived;
    private boolean mIsLoadEntriesReceived;
    private boolean mIsWorkProfileTab;
    private LoadingViewController mLoadingViewController;
    private boolean mResumed;
    private ApplicationsState.Session mSession;
    private SharedPreferences mSharedPreferences;
    private SettingsSpinnerAdapter mSpinnerAdapter;
    private int mSpinnerPosition;
    private SettingsSpinnerPreference mSpinnerPreference;
    private boolean mWorkProfileEnabled;
    private ApplicationsState.AppEntry mWorkProfileEntry;

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onAllSizesComputed() {
    }

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onLauncherInfoChanged() {
    }

    @Override // android.widget.AdapterView.OnItemSelectedListener
    public void onNothingSelected(AdapterView adapterView) {
    }

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onPackageIconChanged() {
    }

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onPackageListChanged() {
    }

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onPackageSizeChanged(String str) {
    }

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onRunningStateChanged(boolean z) {
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        FragmentActivity activity = getActivity();
        this.mContext = getContext();
        ApplicationsState applicationsState = ApplicationsState.getInstance(activity.getApplication());
        this.mApplicationsState = applicationsState;
        this.mSession = applicationsState.newSession(this);
        boolean z = false;
        this.mSharedPreferences = this.mContext.getApplicationContext().getSharedPreferences("filter_type_file", 0);
        createWorkProfileEntryIfNeeded();
        if (getArguments() != null && getArguments().getInt(":settings:show_fragment_tab", 0) == 1) {
            z = true;
        }
        this.mIsWorkProfileTab = z;
        FlipendoAppStateRecentlyUsedBridge flipendoAppStateRecentlyUsedBridge = new FlipendoAppStateRecentlyUsedBridge(activity, this.mApplicationsState, this, this.mIsWorkProfileTab);
        this.mExtraInfoBridge = flipendoAppStateRecentlyUsedBridge;
        this.mAllowedListController = new AllowedListController(this.mApplicationsState, this, flipendoAppStateRecentlyUsedBridge);
        initSpinner();
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public RecyclerView onCreateRecyclerView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        if (viewGroup instanceof GlifPreferenceLayout) {
            return ((GlifPreferenceLayout) viewGroup).onCreateRecyclerView(layoutInflater, viewGroup, bundle);
        }
        return super.onCreateRecyclerView(layoutInflater, viewGroup, bundle);
    }

    @Override // com.android.settingslib.widget.SettingsBasePreferenceFragment, androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        this.mLoadingViewController = new LoadingViewController(getActivity().findViewById(R.id.loading_container), getActivity().findViewById(R.id.settings_activity_fragment_container));
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        addPreferencesFromResource(R.xml.allowed_app_list_preferences);
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        initWorkProfileIfAvailable();
        resumeAppStateBridge();
        updateLoadingContainer();
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onStop() {
        super.onStop();
        this.mSharedPreferences.edit().putInt("filter_type_key", getFilterType()).apply();
        pauseAppStateBridge();
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        releaseAppStateBridge();
    }

    @Override // android.widget.AdapterView.OnItemSelectedListener
    public void onItemSelected(AdapterView adapterView, View view, int i, long j) {
        if (this.mSpinnerPosition != i) {
            this.mSpinnerPosition = i;
            rebuild();
        }
    }

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onRebuildComplete(ArrayList arrayList) {
        if (arrayList.isEmpty()) {
            return;
        }
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        ApplicationsState.AppEntry appEntry = this.mWorkProfileEntry;
        if (appEntry != null) {
            boolean zIsChecked = isChecked(appEntry);
            ApplicationsState.AppEntry appEntry2 = this.mWorkProfileEntry;
            if (zIsChecked) {
                arrayList2.add(appEntry2);
            } else {
                arrayList3.add(appEntry2);
            }
        }
        PackageManager packageManager = this.mContext.getPackageManager();
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Object obj = arrayList.get(i);
            i++;
            ApplicationsState.AppEntry appEntry3 = (ApplicationsState.AppEntry) obj;
            try {
                packageManager.getApplicationInfo(appEntry3.info.packageName, 0);
                if (((FlipendoAppStateRecentlyUsedBridge.RecentlyUsedState) appEntry3.extraInfo).mIsSystemApp || isChecked(appEntry3)) {
                    arrayList2.add(appEntry3);
                } else {
                    arrayList3.add(appEntry3);
                }
            } catch (Exception e) {
                Log.w("AllowedAppListFragment", "Received package not belongs to current user:" + appEntry3.info.packageName, e);
            }
        }
        this.mAllowedListController.setEssentialEntries(arrayList2);
        this.mAllowedListController.setNonEssentialEntries(arrayList3);
        this.mAllowedListController.refresh();
        if (this.mLoadingViewController.isContentReady()) {
            this.mLoadingViewController.showContent();
        }
    }

    @Override // com.android.settingslib.applications.ApplicationsState.Callbacks
    public void onLoadEntriesCompleted() {
        Log.d("AllowedAppListFragment", "onLoadEntriesCompleted");
        this.mIsLoadEntriesReceived = true;
        rebuild();
    }

    @Override // com.google.android.flipendo.settings.FlipendoAppStateBaseBridge.Callback
    public void onExtraInfoUpdated() {
        Log.d("AllowedAppListFragment", "onExtraInfoUpdated");
        this.mIsBridgeCallbackReceived = true;
        rebuild();
    }

    @Override // com.google.android.flipendo.settings.FlipendoAppStateBaseBridge.Callback
    public void onListItemClicked(ApplicationsState.AppEntry appEntry, boolean z) {
        this.mAllowedListController.updateAppEntries(appEntry, z);
        this.mAllowedListController.refresh();
    }

    private void initSpinner() {
        this.mSpinnerPosition = this.mSharedPreferences.getInt("filter_type_key", 0);
        this.mSpinnerPreference = (SettingsSpinnerPreference) findPreference("filter_spinner");
        SettingsSpinnerAdapter settingsSpinnerAdapter = new SettingsSpinnerAdapter(this.mContext);
        this.mSpinnerAdapter = settingsSpinnerAdapter;
        settingsSpinnerAdapter.addAll(this.mContext.getString(R.string.filter_frequently), this.mContext.getString(R.string.filter_battery), this.mContext.getString(R.string.filter_alphabetically));
        this.mSpinnerPreference.setAdapter(this.mSpinnerAdapter);
        this.mSpinnerPreference.setOnItemSelectedListener(this);
        this.mSpinnerPreference.setSelection(this.mSpinnerPosition);
    }

    private boolean isChecked(ApplicationsState.AppEntry appEntry) {
        return ((FlipendoAppStateRecentlyUsedBridge) this.mExtraInfoBridge).isChecked(appEntry);
    }

    private boolean initWorkProfileIfAvailable() {
        boolean z = DeviceConfigUtils.getIsWorkProfileLeverEnabled() && WorkProfileManagerImpl.getInstance(this.mContext).isWorkProfilePresent() && !DeviceConfigUtils.isWorkProfileTabEnabled();
        this.mWorkProfileEnabled = z;
        return z;
    }

    private void createWorkProfileEntryIfNeeded() {
        if (initWorkProfileIfAvailable()) {
            ApplicationInfo applicationInfo = new ApplicationInfo();
            applicationInfo.sourceDir = "unused_source_dir";
            FlipendoAppStateRecentlyUsedBridge.RecentlyUsedState recentlyUsedState = new FlipendoAppStateRecentlyUsedBridge.RecentlyUsedState();
            recentlyUsedState.mIsWorkProfile = true;
            ApplicationsState.AppEntry appEntry = new ApplicationsState.AppEntry(this.mContext, applicationInfo, -1L);
            this.mWorkProfileEntry = appEntry;
            appEntry.label = getString(R.string.work_profile_entry_title);
            ApplicationsState.AppEntry appEntry2 = this.mWorkProfileEntry;
            appEntry2.extraInfo = recentlyUsedState;
            appEntry2.icon = getWorkProfileEntryIcon();
        }
    }

    private Drawable getWorkProfileEntryIcon() {
        return this.mContext.getDrawable(SettingsThemeHelper.isExpressiveTheme(this.mContext) ? R.drawable.ic_expressive_work_app_badge : R.drawable.ic_work_app_badge);
    }

    private void updateLoadingContainer() {
        boolean z = this.mIsLoadEntriesReceived;
        LoadingViewController loadingViewController = this.mLoadingViewController;
        if (z) {
            loadingViewController.showContent();
        } else {
            loadingViewController.showLoadingViewDelayed();
        }
    }

    private void resumeAppStateBridge() {
        Log.d("AllowedAppListFragment", "resumeAppStateBridge: " + this.mResumed);
        if (this.mResumed) {
            return;
        }
        this.mResumed = true;
        this.mSession.onResume();
        FlipendoAppStateBaseBridge flipendoAppStateBaseBridge = this.mExtraInfoBridge;
        if (flipendoAppStateBaseBridge != null) {
            flipendoAppStateBaseBridge.resume();
        }
        rebuild();
    }

    private void pauseAppStateBridge() {
        if (this.mResumed) {
            Log.d("AllowedAppListFragment", "pauseAppStateBridge");
            this.mResumed = false;
            this.mSession.onPause();
            FlipendoAppStateBaseBridge flipendoAppStateBaseBridge = this.mExtraInfoBridge;
            if (flipendoAppStateBaseBridge != null) {
                flipendoAppStateBaseBridge.pause();
            }
        }
    }

    private void releaseAppStateBridge() {
        Log.d("AllowedAppListFragment", "releaseAppStateBridge");
        this.mSession.onDestroy();
        FlipendoAppStateBaseBridge flipendoAppStateBaseBridge = this.mExtraInfoBridge;
        if (flipendoAppStateBaseBridge != null) {
            flipendoAppStateBaseBridge.release();
        }
    }

    private void rebuild() {
        if (allAppsEntriesNotLoaded()) {
            Log.d("AllowedAppListFragment", "Do not rebuild the list since all app entries not ready");
        } else {
            ThreadUtils.postOnBackgroundThread(new Runnable() { // from class: com.google.android.flipendo.settings.AllowedAppListFragment$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AllowedAppListFragment.this.lambda$rebuild$0();
                }
            });
        }
    }


    public /* synthetic */ void lambda$rebuild$0() {
        ApplicationsState.AppFilter appFilter;
        if (getFilterType() == 1) {
            appFilter = FlipendoAppStateRecentlyUsedBridge.FILTER_APP_BATTERY_USAGE;
        } else {
            appFilter = FlipendoAppStateRecentlyUsedBridge.FILTER_APP_LAUNCH_COUNTS;
        }
        this.mSession.rebuild(new ApplicationsState.CompoundFilter(new ApplicationsState.CompoundFilter(new ApplicationsState.CompoundFilter(appFilter, ApplicationsState.FILTER_DOWNLOADED_AND_LAUNCHER), ApplicationsState.FILTER_NOT_HIDE), this.mIsWorkProfileTab ? ApplicationsState.FILTER_WORK : ApplicationsState.FILTER_PERSONAL), getAppEntryComparator(), false);
    }

    private boolean allAppsEntriesNotLoaded() {
        if (this.mIsLoadEntriesReceived) {
            return (this.mExtraInfoBridge == null || this.mIsBridgeCallbackReceived) ? false : true;
        }
        return true;
    }

    private Comparator getAppEntryComparator() {
        int filterType = getFilterType();
        if (filterType == 0) {
            return FlipendoAppStateRecentlyUsedBridge.LAUNCH_COUNTS_COMPARATOR;
        }
        if (filterType == 1) {
            return FlipendoAppStateRecentlyUsedBridge.BATTERY_USAGE_COMPARATOR;
        }
        return ApplicationsState.ALPHA_COMPARATOR;
    }

    int getFilterType() {
        return this.mSpinnerPosition;
    }

    boolean isWorkProfileEnabled() {
        return this.mWorkProfileEnabled;
    }
}
