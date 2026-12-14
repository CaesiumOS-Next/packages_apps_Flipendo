package com.google.android.flipendo.settings;

import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.provider.SearchIndexablesContract;
import android.provider.SearchIndexablesProvider;
import com.google.android.flipendo.R;


public class AllowedAppListSearchProvider extends SearchIndexablesProvider {
    static String INDEX_RAW_INTENT_ACTION = "android.settings.batterysaver.flipendo";

    public boolean onCreate() {
        return true;
    }

    public Cursor queryXmlResources(String[] strArr) {
        return new MatrixCursor(SearchIndexablesContract.INDEXABLES_XML_RES_COLUMNS);
    }

    public Cursor queryRawData(String[] strArr) {
        Context context = getContext();
        if (context == null) {
            return null;
        }
        String[] strArr2 = SearchIndexablesContract.INDEXABLES_RAW_COLUMNS;
        Object[] objArr = new Object[strArr2.length];
        objArr[12] = context.getString(R.string.allowed_app_list_indexing_key);
        objArr[1] = context.getString(R.string.extreme_battery_saver_label);
        objArr[9] = INDEX_RAW_INTENT_ACTION;
        objArr[10] = context.getPackageName();
        objArr[11] = AllowedAppListSelectionActivity.class.getName();
        objArr[5] = context.getString(R.string.allowed_app_list_search_keywords);
        MatrixCursor matrixCursor = new MatrixCursor(strArr2);
        matrixCursor.addRow(objArr);
        return matrixCursor;
    }

    public Cursor queryNonIndexableKeys(String[] strArr) {
        return new MatrixCursor(SearchIndexablesContract.NON_INDEXABLES_KEYS_COLUMNS);
    }
}
