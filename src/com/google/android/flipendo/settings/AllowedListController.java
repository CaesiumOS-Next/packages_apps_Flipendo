package com.google.android.flipendo.settings;

import androidx.preference.Preference;
import androidx.preference.PreferenceGroup;
import com.android.settingslib.applications.ApplicationsState;
import java.util.ArrayList;
import java.util.Comparator;


class AllowedListController {
    private final FlipendoAppStateBaseBridge mExtraInfoBridge;
    private final AllowedAppListFragment mFragment;
    private final PreferenceGroup mPreferenceGroup;
    private final ApplicationsState mState;
    ArrayList mEssentialEntries = new ArrayList();
    ArrayList mNonEssentialEntries = new ArrayList();

    AllowedListController(ApplicationsState applicationsState, AllowedAppListFragment allowedAppListFragment, FlipendoAppStateBaseBridge flipendoAppStateBaseBridge) {
        this.mState = applicationsState;
        this.mExtraInfoBridge = flipendoAppStateBaseBridge;
        this.mFragment = allowedAppListFragment;
        PreferenceGroup preferenceGroup = (PreferenceGroup) allowedAppListFragment.findPreference("allowed_app_list_apps");
        this.mPreferenceGroup = preferenceGroup;
        preferenceGroup.setOrderingAsAdded(false);
        preferenceGroup.setVisible(false);
    }

    void updateAppEntries(ApplicationsState.AppEntry appEntry, boolean z) {
        if (z) {
            updateEssentialEntries(this.mEssentialEntries, appEntry);
            this.mNonEssentialEntries.remove(appEntry);
        } else {
            updateNonEssentialEntries(appEntry, FlipendoAppStateRecentlyUsedBridge.getRecentlyUsedState(appEntry).mIsWorkProfile, this.mFragment.getFilterType());
            this.mEssentialEntries.remove(appEntry);
        }
    }

    void refresh() {
        ArrayList arrayList = this.mEssentialEntries;
        int size = arrayList.size();
        int i = 2;
        int i2 = 0;
        int i3 = 0;
        while (i3 < size) {
            Object obj = arrayList.get(i3);
            i3++;
            addAppEntryToGroup((ApplicationsState.AppEntry) obj, i);
            i++;
        }
        ArrayList arrayList2 = this.mNonEssentialEntries;
        int size2 = arrayList2.size();
        int i4 = 1002;
        while (i2 < size2) {
            Object obj2 = arrayList2.get(i2);
            i2++;
            addAppEntryToGroup((ApplicationsState.AppEntry) obj2, i4);
            i4++;
        }
        removeUnusedPreferences();
        this.mPreferenceGroup.setVisible(true);
    }

    void setEssentialEntries(ArrayList arrayList) {
        updateEssentialEntries(arrayList, null);
    }

    void setNonEssentialEntries(ArrayList arrayList) {
        this.mNonEssentialEntries = arrayList;
    }

    private void updateEssentialEntries(ArrayList arrayList, ApplicationsState.AppEntry appEntry) {
        if (appEntry == null) {
            separateAndReorderEssentialList(arrayList, null, findWorkProfileEntry(arrayList));
        } else if (FlipendoAppStateRecentlyUsedBridge.getRecentlyUsedState(appEntry).mIsWorkProfile) {
            separateAndReorderEssentialList(arrayList, null, appEntry);
        } else {
            separateAndReorderEssentialList(arrayList, appEntry, findWorkProfileEntry(arrayList));
        }
    }

    private void separateAndReorderEssentialList(ArrayList arrayList, ApplicationsState.AppEntry appEntry, ApplicationsState.AppEntry appEntry2) {
        reorderEssentialList(createEssentialAppEntries(arrayList, false, appEntry), createEssentialAppEntries(arrayList, true, null), appEntry2);
    }

    private ArrayList createEssentialAppEntries(ArrayList arrayList, boolean z, ApplicationsState.AppEntry appEntry) {
        ArrayList arrayList2 = new ArrayList();
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Object obj = arrayList.get(i);
            i++;
            ApplicationsState.AppEntry appEntry2 = (ApplicationsState.AppEntry) obj;
            if (z == FlipendoAppStateRecentlyUsedBridge.getRecentlyUsedState(appEntry2).mIsSystemApp) {
                arrayList2.add(appEntry2);
            }
        }
        if (appEntry != null) {
            arrayList2.add(appEntry);
        }
        arrayList2.sort(ApplicationsState.ALPHA_COMPARATOR);
        return arrayList2;
    }

    private void reorderEssentialList(ArrayList arrayList, ArrayList arrayList2, ApplicationsState.AppEntry appEntry) {
        this.mEssentialEntries.clear();
        if (appEntry != null) {
            this.mEssentialEntries.add(appEntry);
        }
        this.mEssentialEntries.addAll(arrayList);
        this.mEssentialEntries.addAll(arrayList2);
    }

    private void updateNonEssentialEntries(ApplicationsState.AppEntry appEntry, boolean z, int i) {
        ArrayList arrayList = this.mNonEssentialEntries;
        if (z) {
            arrayList.add(0, appEntry);
            return;
        }
        arrayList.add(appEntry);
        this.mNonEssentialEntries.sort(getComparatorByType(i));
        ApplicationsState.AppEntry appEntryFindWorkProfileEntry = findWorkProfileEntry(this.mNonEssentialEntries);
        if (appEntryFindWorkProfileEntry != null) {
            this.mNonEssentialEntries.add(0, appEntryFindWorkProfileEntry);
        }
    }

    private ApplicationsState.AppEntry findWorkProfileEntry(ArrayList arrayList) {
        ApplicationsState.AppEntry appEntry = null;
        if (!this.mFragment.isWorkProfileEnabled()) {
            return null;
        }
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Object obj = arrayList.get(i);
            i++;
            ApplicationsState.AppEntry appEntry2 = (ApplicationsState.AppEntry) obj;
            if (FlipendoAppStateRecentlyUsedBridge.getRecentlyUsedState(appEntry2).mIsWorkProfile) {
                appEntry = appEntry2;
                break;
            }
        }
        if (appEntry != null) {
            arrayList.remove(appEntry);
        }
        return appEntry;
    }

    private static Comparator getComparatorByType(int i) {
        if (i == 0) {
            return FlipendoAppStateRecentlyUsedBridge.LAUNCH_COUNTS_COMPARATOR;
        }
        if (i == 1) {
            return FlipendoAppStateRecentlyUsedBridge.BATTERY_USAGE_COMPARATOR;
        }
        return ApplicationsState.ALPHA_COMPARATOR;
    }

    private void addAppEntryToGroup(ApplicationsState.AppEntry appEntry, int i) {
        AllowedListAppPreference allowedListAppPreference = (AllowedListAppPreference) this.mFragment.findPreference(Integer.toString(appEntry.info.uid));
        if (allowedListAppPreference == null) {
            allowedListAppPreference = new AllowedListAppPreference(this.mFragment.getContext(), this.mState, appEntry, (FlipendoAppStateRecentlyUsedBridge) this.mExtraInfoBridge);
            this.mPreferenceGroup.addPreference(allowedListAppPreference);
        }
        allowedListAppPreference.setOrder(i);
        allowedListAppPreference.setFilterType(this.mFragment.getFilterType());
    }

    private void removeUnusedPreferences() {
        ArrayList arrayListFetchAppPreferenceKeysFromGroup = fetchAppPreferenceKeysFromGroup();
        ArrayList arrayList = this.mEssentialEntries;
        int size = arrayList.size();
        int i = 0;
        int i2 = 0;
        while (i2 < size) {
            Object obj = arrayList.get(i2);
            i2++;
            arrayListFetchAppPreferenceKeysFromGroup.remove(((ApplicationsState.AppEntry) obj).label);
        }
        ArrayList arrayList2 = this.mNonEssentialEntries;
        int size2 = arrayList2.size();
        int i3 = 0;
        while (i3 < size2) {
            Object obj2 = arrayList2.get(i3);
            i3++;
            arrayListFetchAppPreferenceKeysFromGroup.remove(((ApplicationsState.AppEntry) obj2).label);
        }
        int size3 = arrayListFetchAppPreferenceKeysFromGroup.size();
        while (i < size3) {
            Object obj3 = arrayListFetchAppPreferenceKeysFromGroup.get(i);
            i++;
            Preference preferenceFindPreference = this.mFragment.findPreference((String) obj3);
            if (preferenceFindPreference != null) {
                this.mFragment.getPreferenceScreen().removePreference(preferenceFindPreference);
            }
        }
    }

    private ArrayList fetchAppPreferenceKeysFromGroup() {
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < this.mPreferenceGroup.getPreferenceCount(); i++) {
            Preference preference = this.mPreferenceGroup.getPreference(i);
            if (preference instanceof AllowedListAppPreference) {
                arrayList.add(preference.getKey());
            }
        }
        return arrayList;
    }
}
