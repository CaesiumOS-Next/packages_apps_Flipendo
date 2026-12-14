package com.google.android.flipendo.utils;

import android.util.Log;
import com.google.common.base.Splitter;
import java.util.Iterator;


public abstract class LogUtils {
    public static void logLongMessage(int i, String str, String str2) {
        if (str2 == null) {
            Log.println(i, str, "null");
        } else {
            if (str2.length() < 500) {
                Log.println(i, str, str2);
                return;
            }
            Iterator it = Splitter.fixedLength(500).split(str2).iterator();
            while (it.hasNext()) {
                Log.println(i, str, (String) it.next());
            }
        }
    }
}
