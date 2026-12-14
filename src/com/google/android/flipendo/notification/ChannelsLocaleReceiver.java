package com.google.android.flipendo.notification;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;


public final class ChannelsLocaleReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (!"android.intent.action.LOCALE_CHANGED".equals(intent.getAction())) {
            Log.w("ChannelsLocaleReceiver", "Unknown action for ChannelsLocaleReceiver: " + intent.getAction());
            return;
        }
        Log.d("ChannelsLocaleReceiver", "Updating notification channels...");
        for (AppChannels appChannels : AppChannels.values()) {
            appChannels.createNotificationChannel(context);
        }
    }
}
