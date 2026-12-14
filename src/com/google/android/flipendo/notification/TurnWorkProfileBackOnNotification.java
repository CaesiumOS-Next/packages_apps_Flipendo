package com.google.android.flipendo.notification;

import android.app.NotificationManager;
import android.app.admin.DevicePolicyManager;
import android.content.Context;
import com.google.android.flipendo.R;
import com.google.android.flipendo.receiver.TurnOnWorkProfileBroadcastReceiver;
import java.util.function.Supplier;


public abstract class TurnWorkProfileBackOnNotification {
    public static final int NOTIFICATION_ID = 789;

    public static void show(final Context context) {
        DevicePolicyManager devicePolicyManager = (DevicePolicyManager) context.getSystemService(DevicePolicyManager.class);
        ((NotificationManager) context.getSystemService(NotificationManager.class)).notify(NOTIFICATION_ID, AppChannels.STATUS.createNotificationBuilder(context, devicePolicyManager.getResources().getString("Flipendo.WORK_PROFILE_BACK_ON_NOTIFICATION_TEXT", new Supplier() { // from class: com.google.android.flipendo.notification.TurnWorkProfileBackOnNotification$$ExternalSyntheticLambda1
            @Override // java.util.function.Supplier
            public final Object get() {
                return context.getString(R.string.work_profile_back_on_notification_text);
            }
        })).setContentTitle(devicePolicyManager.getResources().getString("Flipendo.WORK_PROFILE_BACK_ON_NOTIFICATION_TITLE", new Supplier() { // from class: com.google.android.flipendo.notification.TurnWorkProfileBackOnNotification$$ExternalSyntheticLambda0
            @Override // java.util.function.Supplier
            public final Object get() {
                return context.getString(R.string.work_profile_back_on_notification_title);
            }
        })).setContentIntent(TurnOnWorkProfileBroadcastReceiver.getPendingIntent(context)).setOnlyAlertOnce(true).setAutoCancel(true).build());
    }

    public static void hide(Context context) {
        ((NotificationManager) context.getSystemService(NotificationManager.class)).cancel(NOTIFICATION_ID);
    }
}
