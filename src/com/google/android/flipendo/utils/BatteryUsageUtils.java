package com.google.android.flipendo.utils;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;


public abstract class BatteryUsageUtils {
    static final Uri BATTERY_USAGE_URI = new Uri.Builder().scheme("content").authority("com.google.android.settings.fuelgauge.provider").appendPath("BatteryUsageState").build();

    public static List getAllBatteryUsageData(Context context) {
        Cursor cursorQuery = context.getContentResolver().query(BATTERY_USAGE_URI, null, null, null, null);
        if (cursorQuery != null) {
            try {
                if (cursorQuery.getCount() != 0) {
                    ArrayList arrayList = new ArrayList();
                    while (cursorQuery.moveToNext()) {
                        insertData(arrayList, cursorQuery);
                    }
                    Log.d("BatteryUsageUtils", "getAllBatteryUsageData():" + arrayList.size());
                    cursorQuery.close();
                    return arrayList;
                }
            } catch (Throwable th) {
                if (cursorQuery == null) {
                    throw th;
                }
                try {
                    cursorQuery.close();
                    throw th;
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                    throw th;
                }
            }
        }
        Log.w("BatteryUsageUtils", "cursor is null or not data found");
        if (cursorQuery != null) {
            cursorQuery.close();
        }
        return null;
    }

    private static void insertData(List list, Cursor cursor) {
        list.add(new BatteryUsageData(cursor.getLong(cursor.getColumnIndex("userId")), cursor.getString(cursor.getColumnIndex("packageName")), cursor.getDouble(cursor.getColumnIndex("percentage")), cursor.getLong(cursor.getColumnIndex("foregroundElapsedTime")), cursor.getLong(cursor.getColumnIndex("backgroundElapsedTime"))));
    }
}
