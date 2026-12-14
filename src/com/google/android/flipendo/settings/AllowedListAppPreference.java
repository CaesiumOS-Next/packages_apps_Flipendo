package com.google.android.flipendo.settings;

import android.content.Context;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;
import com.android.settingslib.applications.ApplicationsState;
import com.android.settingslib.widget.AppPreference;
import com.google.android.flipendo.R;


class AllowedListAppPreference extends AppPreference {
    private final ApplicationsState.AppEntry mAppEntry;
    private final Context mContext;
    private final FlipendoAppStateRecentlyUsedBridge mExtraInfoBridge;
    private int mFilterType;

    AllowedListAppPreference(Context context, ApplicationsState applicationsState, ApplicationsState.AppEntry appEntry, FlipendoAppStateRecentlyUsedBridge flipendoAppStateRecentlyUsedBridge) {
        super(context);
        setWidgetLayoutResource(R.layout.allowed_apps_list_widget);
        this.mContext = context;
        this.mExtraInfoBridge = flipendoAppStateRecentlyUsedBridge;
        this.mAppEntry = appEntry;
        applicationsState.ensureIcon(appEntry);
        setIcon(appEntry.icon);
        setTitle(appEntry.label);
        setKey(Integer.toString(appEntry.info.uid));
        setSelectable(!flipendoAppStateRecentlyUsedBridge.isSystemApp(appEntry));
    }

    public void setFilterType(int i) {
        if (i != this.mFilterType) {
            this.mFilterType = i;
            notifyChanged();
        }
    }

    @Override // androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        Preference.OnPreferenceClickListener onPreferenceClickListener;
        super.onBindViewHolder(preferenceViewHolder);
        boolean zIsSystemApp = this.mExtraInfoBridge.isSystemApp(this.mAppEntry);
        boolean zIsChecked = this.mExtraInfoBridge.isChecked(this.mAppEntry);
        boolean zIsWorkProfile = this.mExtraInfoBridge.isWorkProfile(this.mAppEntry);
        preferenceViewHolder.itemView.setContentDescription(getAccessibilityDescription(this.mAppEntry.label, zIsChecked, !zIsSystemApp));
        ImageView imageView = (ImageView) preferenceViewHolder.findViewById(R.id.checkbox_widget);
        int i = 8;
        imageView.setVisibility(!zIsSystemApp ? 0 : 8);
        if (zIsSystemApp) {
            onPreferenceClickListener = null;
        } else {
            imageView.setImageDrawable(this.mExtraInfoBridge.getCheckedIcon(zIsChecked));
            onPreferenceClickListener = this.mExtraInfoBridge.getOnPreferenceClickListener(this.mAppEntry, this, this.mFilterType);
        }
        setOnPreferenceClickListener(onPreferenceClickListener);
        TextView textView = (TextView) preferenceViewHolder.findViewById(R.id.battery_usage);
        if (!zIsWorkProfile && !zIsSystemApp && !zIsChecked && this.mFilterType == 1) {
            i = 0;
        }
        textView.setVisibility(i);
        textView.setText(this.mExtraInfoBridge.getBatteryUsage(this.mAppEntry));
    }

    private String getAccessibilityDescription(String str, boolean z, boolean z2) {
        int i;
        if (z2) {
            i = z ? R.string.allowed_app_list_essential_apps_a11y : R.string.allowed_app_list_non_essential_apps_a11y;
        } else {
            i = R.string.allowed_app_list_fixed_essential_apps_a11y;
        }
        return this.mContext.getString(i, str);
    }
}
