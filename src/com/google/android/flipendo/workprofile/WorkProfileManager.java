package com.google.android.flipendo.workprofile;

import android.content.Context;
import android.util.Log;
import com.android.settingslib.fuelgauge.BatteryUtils;


public interface WorkProfileManager {
    boolean isWorkAppInForeground();

    boolean isWorkProfilePresent();

    boolean isWorkProfilePresentAndOn();

    void restoreWorkProfile();

    void turnOffWorkProfile();

    void turnOnWorkProfile(boolean z);

    static boolean isWorkProfile(Context context) {
        boolean zIsWorkProfile = BatteryUtils.isWorkProfile(context);
        Log.i("WorkProfileManager", "isWorkProfile: " + zIsWorkProfile);
        return zIsWorkProfile;
    }
}
