package com.google.android.flipendo.utils;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.util.Log;
import androidx.fragment.app.FragmentActivity;
import com.android.settingslib.activityembedding.ActivityEmbeddingUtils;


public abstract class SplitModeUtils {
    public static boolean isInMultiPaneUi(FragmentActivity fragmentActivity, Intent intent) {
        if (ActivityEmbeddingUtils.isEmbeddingActivityEnabled(fragmentActivity)) {
            return ((intent.getFlags() & 268435456) != 0 || fragmentActivity.isTaskRoot()) && intent.getAction() != null;
        }
        return false;
    }

    public static boolean startMultiPaneUi(FragmentActivity fragmentActivity, Intent intent) {
        try {
            fragmentActivity.startActivity(new Intent("android.settings.SETTINGS_EMBED_DEEP_LINK_ACTIVITY").setPackage("com.android.settings").replaceExtras(intent).putExtra("android.provider.extra.SETTINGS_EMBEDDED_DEEP_LINK_INTENT_URI", intent.toUri(1)).putExtra("android.provider.extra.SETTINGS_EMBEDDED_DEEP_LINK_HIGHLIGHT_MENU_KEY", "top_level_battery").addFlags(33554432));
            return true;
        } catch (ActivityNotFoundException e) {
            Log.e("SplitModeUtils", "Deep link homepage is not available to show 2-pane UI", e);
            return false;
        }
    }
}
