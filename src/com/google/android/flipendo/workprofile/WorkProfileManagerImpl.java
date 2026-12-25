package com.google.android.flipendo.workprofile;

import android.app.ActivityTaskManager;
import android.app.IActivityTaskManager;
import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.os.RemoteException;
import android.os.UserHandle;
import android.os.UserManager;
import android.util.Log;
import com.google.android.flipendo.InternalStateController;
import com.google.android.flipendo.notification.TurnWorkProfileBackOnNotification;
import com.google.android.flipendo.utils.AllowedAppsUtils;
import java.util.Optional;


public final class WorkProfileManagerImpl implements WorkProfileManager {
    private static WorkProfileManager sInstance;
    private final IActivityTaskManager mActivityTaskManager;
    private final Context mContext;
    private final InternalStateController mInternalStateController;
    private final UserManager mUserManager;

    public static synchronized WorkProfileManager getInstance(Context context) {
        WorkProfileManager workProfileManagerImpl;
        try {
            workProfileManagerImpl = sInstance;
            if (workProfileManagerImpl == null) {
                workProfileManagerImpl = new WorkProfileManagerImpl(context);
            }
            sInstance = workProfileManagerImpl;
        } catch (Throwable th) {
            throw th;
        }
        return workProfileManagerImpl;
    }

    private WorkProfileManagerImpl(Context context) {
        Context applicationContext = context.getApplicationContext();
        this.mContext = applicationContext;
        this.mActivityTaskManager = ActivityTaskManager.getService();
        this.mInternalStateController = InternalStateController.getInstance(applicationContext);
        this.mUserManager = (UserManager) context.getSystemService(UserManager.class);
    }

    @Override // com.google.android.flipendo.workprofile.WorkProfileManager
    public void restoreWorkProfile() {
        Log.i("WorkProfileManagerImpl", "Trying to turn work profile back on.");
        turnOnWorkProfile(false);
        this.mInternalStateController.setTurnedOffWorkProfile(false);
    }

    @Override // com.google.android.flipendo.workprofile.WorkProfileManager
    public void turnOnWorkProfile(boolean z) {
        Optional workProfile = getWorkProfile();
        if (!workProfile.isPresent()) {
            Log.e("WorkProfileManagerImpl", "Could not find work profile to enable.");
            return;
        }
        Log.i("WorkProfileManagerImpl", "Turning on work profile");
        if (((UserManager) this.mContext.getSystemService(UserManager.class)).requestQuietModeEnabled(false, (UserHandle) workProfile.get(), !z ? 1 : 0)) {
            return;
        }
        Log.w("WorkProfileManagerImpl", "Unable to turn work profile back on ourselves.");
        if (z) {
            return;
        }
        TurnWorkProfileBackOnNotification.show(this.mContext);
    }

    @Override // com.google.android.flipendo.workprofile.WorkProfileManager
    public void turnOffWorkProfile() {
        Optional workProfile = getWorkProfile();
        if (!workProfile.isPresent()) {
            Log.i("WorkProfileManagerImpl", "No work profile to disable.");
            return;
        }
        if (this.mUserManager.isQuietModeEnabled((UserHandle) workProfile.get())) {
            Log.i("WorkProfileManagerImpl", "Work profile is already off");
            return;
        }
        try {
            Log.i("WorkProfileManagerImpl", "Turning off work profile");
            this.mUserManager.requestQuietModeEnabled(true, (UserHandle) workProfile.get());
            this.mInternalStateController.setTurnedOffWorkProfile(true);
        } catch (Exception e) {
            Log.e("WorkProfileManagerImpl", "Error turning off work profile", e);
        }
    }

    @Override // com.google.android.flipendo.workprofile.WorkProfileManager
    public boolean isWorkProfilePresent() {
        return getWorkProfile().isPresent();
    }

    @Override // com.google.android.flipendo.workprofile.WorkProfileManager
    public boolean isWorkProfilePresentAndOn() {
        Optional workProfile = getWorkProfile();
        return workProfile.isPresent() && !this.mUserManager.isQuietModeEnabled((UserHandle) workProfile.get());
    }

    @Override // com.google.android.flipendo.workprofile.WorkProfileManager
    public boolean isWorkAppInForeground() {
        Optional workProfile = getWorkProfile();
        if (!workProfile.isPresent()) {
            return false;
        }
        try {
            return ((UserHandle) workProfile.get()).getIdentifier() == this.mActivityTaskManager.getLastResumedActivityUserId();
        } catch (RemoteException unused) {
            return false;
        }
    }

    private Optional getWorkProfile() {
        if (((DevicePolicyManager) this.mContext.getSystemService(DevicePolicyManager.class)).isOrganizationOwnedDeviceWithManagedProfile()) {
            Log.i("WorkProfileManagerImpl", "COPE device");
            return Optional.empty();
        }
        UserHandle managedProfile = AllowedAppsUtils.getManagedProfile(this.mContext);
        if (managedProfile == null) {
            Log.i("WorkProfileManagerImpl", "no work profile");
            return Optional.empty();
        }
        return Optional.of(managedProfile);
    }
}