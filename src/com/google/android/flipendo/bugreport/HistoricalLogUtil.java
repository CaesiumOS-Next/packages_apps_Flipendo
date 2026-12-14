package com.google.android.flipendo.bugreport;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.PowerManager;
import android.os.UserManager;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import com.google.android.flipendo.HistoricalLog;
import com.google.android.flipendo.HistoricalLogEntry;
import com.google.android.flipendo.InternalState;
import com.google.android.flipendo.R;
import com.google.android.flipendo.clock.Clock;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.MessageLite;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;


public abstract class HistoricalLogUtil {
    public static final String DEFAULT_FILE_NAME = "historical_logs";
    static final int MAX_ENTRIES = 20;
    private static Clock sClock = Clock.SYSTEM;

    public static void writeLog(Context context, InternalState internalState, String str) {
        if (!((UserManager) context.getSystemService(UserManager.class)).isUserUnlocked()) {
            writeDirectBootLog(context, internalState, str);
        } else {
            writeLog(context, (HistoricalLogEntry) HistoricalLogEntry.newBuilder().setState(internalState).setTimestamp(sClock.currentTimeMillis()).setPowerSaveMode(isPowerSaveMode(context)).setTimestampLocal(getCurrentDateTime()).setSource(str).build());
        }
    }

    public static void logIntent(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) {
            return;
        }
        if (!((UserManager) context.getSystemService(UserManager.class)).isUserUnlocked()) {
            logDirectBootIntent(context, intent);
        } else {
            getSharedPreferences(context).edit().putString(intent.getAction(), getCurrentDateTime()).commit();
        }
    }

    static void logDirectBootIntent(Context context, Intent intent) {
        getDeviceEncryptedSharedPreferences(context).edit().putString(intent.getAction(), getCurrentDateTime()).commit();
    }

    public static void logSuspendState(Context context, boolean z) {
        try {
            getSharedPreferences(context).edit().putString(z ? "suspend_apps" : "unsuspend_apps", getCurrentDateTime()).commit();
        } catch (Exception e) {
            Log.e("HistoricalLogUtil", "logSuspendState failed", e);
        }
    }

    public static void logWallpaperDimEvent(Context context, boolean z) {
        try {
            getSharedPreferences(context).edit().putString(z ? "dim_wallpaper_event" : "dim_wallpaper_reset_event", getCurrentDateTime()).commit();
        } catch (Exception e) {
            Log.e("HistoricalLogUtil", "logWallpaperDimState failed", e);
        }
    }

    private static void writeLog(Context context, HistoricalLogEntry historicalLogEntry) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        String keyLogs = getKeyLogs(context);
        HistoricalLog logFromString = parseLogFromString(sharedPreferences.getString(keyLogs, ""));
        HistoricalLog.Builder builder = (HistoricalLog.Builder) logFromString.toBuilder();
        if (logFromString.getLogEntryCount() >= MAX_ENTRIES) {
            builder.removeLogEntry(0);
        }
        builder.addLogEntry(historicalLogEntry);
        sharedPreferences.edit().putString(keyLogs, Base64.encodeToString(((HistoricalLog) builder.build()).toByteArray(), 0)).apply();
    }

    public static void writeDirectBootLog(Context context, InternalState internalState, String str) {
        getDeviceEncryptedSharedPreferences(context).edit().putString(getDeviceEncryptedKeyLog(context), Base64.encodeToString(((HistoricalLogEntry) HistoricalLogEntry.newBuilder().setState(internalState).setDirectBoot(true).setTimestamp(sClock.currentTimeMillis()).setPowerSaveMode(isPowerSaveMode(context)).setTimestampLocal(getCurrentDateTime()).setSource(str).build()).toByteArray(), 0)).apply();
    }

    public static void moveDirectBootLog(Context context) {
        SharedPreferences deviceEncryptedSharedPreferences = getDeviceEncryptedSharedPreferences(context);
        String string = deviceEncryptedSharedPreferences.getString("android.os.action.POWER_SAVE_MODE_CHANGED", "");
        if (!TextUtils.isEmpty(string)) {
            getSharedPreferences(context).edit().putString("android.os.action.POWER_SAVE_MODE_CHANGED", string).commit();
        }
        HistoricalLogEntry logEntryFromString = parseLogEntryFromString(deviceEncryptedSharedPreferences.getString(getDeviceEncryptedKeyLog(context), ""));
        if (!logEntryFromString.hasState()) {
            Log.d("HistoricalLogUtil", "No direct boot log");
        } else {
            writeLog(context, logEntryFromString);
            deviceEncryptedSharedPreferences.edit().clear().apply();
        }
    }

    private static String getDeviceEncryptedKeyLog(Context context) {
        return context.getString(R.string.shared_pref_historical_log_directboot_key);
    }

    private static String getKeyLogs(Context context) {
        return context.getString(R.string.shared_pref_historical_log_logs_key);
    }

    static SharedPreferences getSharedPreferences(Context context) {
        return context.getSharedPreferences(DEFAULT_FILE_NAME, 0);
    }

    public static SharedPreferences getDeviceEncryptedSharedPreferences(Context context) {
        return context.createDeviceProtectedStorageContext().getSharedPreferences("device_log", 0);
    }

    private static HistoricalLogEntry parseLogEntryFromString(String str) {
        return (HistoricalLogEntry) parseProtoFromString(str, HistoricalLogEntry.getDefaultInstance());
    }

    private static HistoricalLog parseLogFromString(String str) {
        return (HistoricalLog) parseProtoFromString(str, HistoricalLog.getDefaultInstance());
    }

    private static boolean isPowerSaveMode(Context context) {
        return ((PowerManager) context.getSystemService(PowerManager.class)).isPowerSaveMode();
    }

    private static String getCurrentDateTime() {
        return new SimpleDateFormat("MMM dd,yyyy HH:mm:ss", Locale.getDefault()).format(new Date(System.currentTimeMillis()));
    }

    private static MessageLite parseProtoFromString(String str, MessageLite messageLite) {
        if (str.isEmpty()) {
            return messageLite.getDefaultInstanceForType();
        }
        try {
            return (MessageLite) messageLite.getParserForType().parseFrom(Base64.decode(str, 0));
        } catch (InvalidProtocolBufferException e) {
            Log.e("HistoricalLogUtil", "Failed to deserialize proto class", e);
            return messageLite.getDefaultInstanceForType();
        }
    }

    static void printHistoricalLog(Context context, final PrintWriter printWriter) {
        printWriter.println("\tPast:");
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        List logEntryList = parseLogFromString(sharedPreferences.getString(getKeyLogs(context), "")).getLogEntryList();
        if (logEntryList.isEmpty()) {
            printWriter.println("   No past logs.");
        } else {
            logEntryList.forEach(new Consumer() { // from class: com.google.android.flipendo.bugreport.HistoricalLogUtil$$ExternalSyntheticLambda0
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    printWriter.println(HistoricalLogUtil.toString((HistoricalLogEntry) obj));
                }
            });
        }
        printWriter.println("\tIntents:");
        printEvent(sharedPreferences, printWriter, "android.intent.action.BOOT_COMPLETED");
        printEvent(sharedPreferences, printWriter, "android.os.action.POWER_SAVE_MODE_CHANGED");
        printWriter.println("\tWallpaper dim:");
        printEvent(sharedPreferences, printWriter, "dim_wallpaper_event");
        printEvent(sharedPreferences, printWriter, "dim_wallpaper_reset_event");
        printWriter.println("\tSuspend state:");
        printEvent(sharedPreferences, printWriter, "suspend_apps");
        printEvent(sharedPreferences, printWriter, "unsuspend_apps");
    }

    private static String toString(HistoricalLogEntry historicalLogEntry) {
        return String.format("%s\t%s\t%s\tsaverMode:%b\tdirectBoot:%b", historicalLogEntry.getTimestampLocal(), historicalLogEntry.getSource(), historicalLogEntry.getState(), Boolean.valueOf(historicalLogEntry.getPowerSaveMode()), Boolean.valueOf(historicalLogEntry.getDirectBoot()));
    }

    private static void printEvent(SharedPreferences sharedPreferences, PrintWriter printWriter, String str) {
        printWriter.println(String.format("%s %s", str, sharedPreferences.getString(str, "")));
    }

    static void overrideClock(Clock clock) {
        sClock = clock;
    }
}
