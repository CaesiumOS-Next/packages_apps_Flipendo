package com.google.android.flipendo.notification;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Bundle;
import androidx.core.app.NotificationCompat;
import com.google.android.flipendo.R;

public enum AppChannels {
    DISCOVERY("EXTREME_BATTERY_SAVER_PROMO", NotificationStyle.SETTINGS, R.string.promo_notification_channel_title, 2, NotificationSoundMode.DEFAULT),
    REPAUSE("EXTREME_BATTERY_SAVER_RESUSPEND", NotificationStyle.EXTREME_BATTERY_SAVER, R.string.resuspend_notification_channel_title, 4, NotificationSoundMode.SILENT),
    STATUS("EXTREME_BATTERY_SAVER_TURNED_ON", NotificationStyle.SETTINGS, R.string.turned_on_notification_channel_title, 3, NotificationSoundMode.DEFAULT),
    SYSTEM("EXTREME_BATTERY_SAVER", NotificationStyle.SETTINGS, R.string.service_notification_channel_title, 2, NotificationSoundMode.DEFAULT),
    ENABLE("ENABLE", NotificationStyle.SETTINGS, R.string.enable_notification_channel_title, 2, NotificationSoundMode.DEFAULT);

    private final String mId;
    private final int mImportance;
    private final NotificationSoundMode mSoundMode;
    private final NotificationStyle mStyle;
    private final int mTitle;

    AppChannels(String id, NotificationStyle style, int title, int importance, NotificationSoundMode soundMode) {
        this.mId = id;
        this.mStyle = style;
        this.mTitle = title;
        this.mImportance = importance;
        this.mSoundMode = soundMode;
    }

    public String createNotificationChannel(Context context) {
        NotificationChannel notificationChannel = new NotificationChannel(this.mId, context.getString(this.mTitle), this.mImportance);
        if (this.mSoundMode == NotificationSoundMode.SILENT) {
            notificationChannel.setSound(null, null);
        }
        ((NotificationManager) context.getSystemService(NotificationManager.class)).createNotificationChannel(notificationChannel);
        return this.mId;
    }

    public NotificationCompat.Builder createNotificationBuilder(Context context, String str) {
        Bundle bundle = new Bundle();
        bundle.putString("android.substName", context.getString(getAppName()));
        return new NotificationCompat.Builder(context, createNotificationChannel(context)).setExtras(bundle).setSmallIcon(getIcon()).setContentText(str).setStyle(new NotificationCompat.BigTextStyle().bigText(str)).setColor(context.getColor(R.color.google_blue300)).setLocalOnly(true);
    }

    public String getId() {
        return this.mId;
    }

    private int getAppName() {
        return this.mStyle.getAppName();
    }

    private int getIcon() {
        return this.mStyle.getIcon();
    }
}
