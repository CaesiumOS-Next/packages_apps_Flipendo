package com.google.android.flipendo.settings;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import com.android.settingslib.widget.ProfileSelectFragment;


public class AllowedAppListProfileSelectFragment extends ProfileSelectFragment {
    @Override // com.android.settingslib.widget.ProfileSelectFragment
    public Fragment createFragment(int i) {
        AllowedAppListFragment allowedAppListFragment = new AllowedAppListFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(":settings:show_fragment_tab", i == 0 ? 0 : 1);
        allowedAppListFragment.setArguments(bundle);
        return allowedAppListFragment;
    }
}
