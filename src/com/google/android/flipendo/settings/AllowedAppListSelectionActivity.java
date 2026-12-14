package com.google.android.flipendo.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.fragment.app.Fragment;
import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity;
import com.google.android.flipendo.R;
import com.google.android.flipendo.utils.AllowedAppsUtils;
import com.google.android.flipendo.utils.SplitModeUtils;


public class AllowedAppListSelectionActivity extends CollapsingToolbarBaseActivity {
    @Override // com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.base_settings_activity);
        Intent intent = getIntent();
        if (SplitModeUtils.isInMultiPaneUi(this, intent) && SplitModeUtils.startMultiPaneUi(this, intent)) {
            finish();
        } else if (bundle == null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.settings_activity_fragment_container, getTargetFragment()).commitNow();
        }
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == 16908332) {
            onBackPressed();
        }
        return super.onOptionsItemSelected(menuItem);
    }

    Fragment getTargetFragment() {
        if (AllowedAppsUtils.isWorkProfileTabEnable(getApplicationContext())) {
            return new AllowedAppListProfileSelectFragment();
        }
        return new AllowedAppListFragment();
    }
}
