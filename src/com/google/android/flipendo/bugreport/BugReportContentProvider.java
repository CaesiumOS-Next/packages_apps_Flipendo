package com.google.android.flipendo.bugreport;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.UserManager;
import com.google.android.flipendo.BatterySaverManager;
import com.google.android.flipendo.suspend.SuspensionManager;
import com.google.android.flipendo.workprofile.WorkProfileManager;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.function.Consumer;


public final class BugReportContentProvider extends ContentProvider {
    private static final String TAG = "BugReportCP";

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        return true;
    }

    @Override // android.content.ContentProvider
    public void dump(FileDescriptor fileDescriptor, final PrintWriter printWriter, String[] strArr) {
        Context context = getContext();
        if (context == null) {
            printWriter.println("Failed to dump Flipendo state: null context.");
            return;
        }
        if (WorkProfileManager.isWorkProfile(context)) {
            return;
        }
        if (!((UserManager) context.getSystemService(UserManager.class)).isUserUnlocked()) {
            printWriter.println("In direct-boot mode, skipping...");
            return;
        }
        printWriter.println("Flipendo state...");
        printWriter.println("\tCurrent:");
        BatterySaverManager.getInstance(context).ifPresent(new Consumer() { // from class: com.google.android.flipendo.bugreport.BugReportContentProvider$$ExternalSyntheticLambda0
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((BatterySaverManager) obj).dump(printWriter);
            }
        });
        HistoricalLogUtil.printHistoricalLog(context, printWriter);
        SuspensionManager.getInstance(context).dump(printWriter);
        printWriter.println();
    }

    @Override // android.content.ContentProvider
    public Cursor query(Uri uri, String[] strArr, String str, String[] strArr2, String str2) {
        throw new UnsupportedOperationException("Unsupported!");
    }

    @Override // android.content.ContentProvider
    public String getType(Uri uri) {
        throw new UnsupportedOperationException("Unsupported!");
    }

    @Override // android.content.ContentProvider
    public Uri insert(Uri uri, ContentValues contentValues) {
        throw new UnsupportedOperationException("Unsupported!");
    }

    @Override // android.content.ContentProvider
    public int delete(Uri uri, String str, String[] strArr) {
        throw new UnsupportedOperationException("Unsupported!");
    }

    @Override // android.content.ContentProvider
    public int update(Uri uri, ContentValues contentValues, String str, String[] strArr) {
        throw new UnsupportedOperationException("Unsupported!");
    }
}
