package com.google.android.flipendo.utils;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.UserHandle;
import android.os.UserManager;
import android.util.Log;


public abstract class AllowedAppsUtils {
    public static UserHandle getManagedProfile(Context context) {
        UserManager userManager = (UserManager) context.getSystemService(UserManager.class);
        for (UserHandle userHandle : userManager.getUserProfiles()) {
            if (userHandle.getIdentifier() != UserHandle.myUserId() && userManager.getUserInfo(userHandle.getIdentifier()).isManagedProfile()) {
                Log.d("AllowedAppsUtils", "profile = " + userHandle);
                return userHandle;
            }
        }
        return null;
    }

    public static boolean isManagedProfile(Context context) {
        return getManagedProfile(context) != null;
    }

    public static int getWorkProfileUserId(Context context) {
        UserHandle managedProfile = getManagedProfile(context);
        if (managedProfile != null) {
            return managedProfile.getIdentifier();
        }
        return -10000;
    }

    public static Context getContextAsUser(Context context, int i) {
        if (i == UserHandle.myUserId()) {
            return context;
        }
        try {
            return context.createPackageContextAsUser("com.android.settings", 0, UserHandle.of(i));
        } catch (PackageManager.NameNotFoundException e) {
            Log.w("AllowedAppsUtils", "Cannot get context for userId: " + i, e);
            return context;
        }
    }

    public static boolean isWorkProfileTabEnable(Context context) {
        return DeviceConfigUtils.isWorkProfileTabEnabled() && isManagedProfile(context);
    }

    public static String getPackageName(String str) {
        String[] strArrSplit = str.split("\\|");
        return strArrSplit.length != 2 ? str : strArrSplit[1];
    }
}
