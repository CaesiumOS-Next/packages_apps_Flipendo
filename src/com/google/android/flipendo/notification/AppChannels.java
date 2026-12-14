package com.google.android.flipendo.notification;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Bundle;
import androidx.core.app.NotificationCompat;
import com.google.android.flipendo.R;

/* JADX WARN: Enum visitor error
jadx.core.utils.exceptions.JadxRuntimeException: Init of enum field 'DISCOVERY' uses external variables
	at jadx.core.dex.visitors.EnumVisitor.createEnumFieldByConstructor(EnumVisitor.java:485)
	at jadx.core.dex.visitors.EnumVisitor.processEnumFieldByField(EnumVisitor.java:399)
	at jadx.core.dex.visitors.EnumVisitor.processEnumFieldByWrappedInsn(EnumVisitor.java:364)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromFilledArray(EnumVisitor.java:349)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInsn(EnumVisitor.java:284)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInvoke(EnumVisitor.java:315)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInsn(EnumVisitor.java:288)
	at jadx.core.dex.visitors.EnumVisitor.convertToEnum(EnumVisitor.java:153)
	at jadx.core.dex.visitors.EnumVisitor.visit(EnumVisitor.java:102)
 */
/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */

public final class AppChannels {
    private static final /* synthetic */ AppChannels[] $VALUES;
    public static final AppChannels DISCOVERY;
    public static final AppChannels ENABLE;
    public static final AppChannels REPAUSE;
    public static final AppChannels STATUS;
    public static final AppChannels SYSTEM;
    private final String mId;
    private final int mImportance;
    private final NotificationSoundMode mSoundMode;
    private final NotificationStyle mStyle;
    private final int mTitle;

    private static /* synthetic */ AppChannels[] $values() {
        return new AppChannels[]{DISCOVERY, REPAUSE, STATUS, SYSTEM, ENABLE};
    }

    public static AppChannels valueOf(String str) {
        return (AppChannels) Enum.valueOf(AppChannels.class, str);
    }

    public static AppChannels[] values() {
        return (AppChannels[]) $VALUES.clone();
    }

    static {
        NotificationStyle notificationStyle = NotificationStyle.SETTINGS;
        NotificationSoundMode notificationSoundMode = NotificationSoundMode.DEFAULT;
        DISCOVERY = new AppChannels("DISCOVERY", 0, "EXTREME_BATTERY_SAVER_PROMO", notificationStyle, R.string.promo_notification_channel_title, 2, notificationSoundMode);
        REPAUSE = new AppChannels("REPAUSE", 1, "EXTREME_BATTERY_SAVER_RESUSPEND", NotificationStyle.EXTREME_BATTERY_SAVER, R.string.resuspend_notification_channel_title, 4, NotificationSoundMode.SILENT);
        STATUS = new AppChannels("STATUS", 2, "EXTREME_BATTERY_SAVER_TURNED_ON", notificationStyle, R.string.turned_on_notification_channel_title, 3, notificationSoundMode);
        SYSTEM = new AppChannels("SYSTEM", 3, "EXTREME_BATTERY_SAVER", notificationStyle, R.string.service_notification_channel_title, 2, notificationSoundMode);
        ENABLE = new AppChannels("ENABLE", 4, "ENABLE", notificationStyle, R.string.enable_notification_channel_title, 2, notificationSoundMode);
        $VALUES = $values();
    }

    private AppChannels(String str, int i, String str2, NotificationStyle notificationStyle, int i2, int i3, NotificationSoundMode notificationSoundMode) {
        super(str, i);
        this.mId = str2;
        this.mStyle = notificationStyle;
        this.mTitle = i2;
        this.mImportance = i3;
        this.mSoundMode = notificationSoundMode;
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
