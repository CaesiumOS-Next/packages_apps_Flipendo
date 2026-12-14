package com.google.android.flipendo.receiver;

import com.google.android.flipendo.BatterySaverManager;
import java.util.function.Consumer;

public final /* synthetic */ class BootCompletedBroadcastReceiver$$ExternalSyntheticLambda0 implements Consumer {
    @Override // java.util.function.Consumer
    public final void accept(Object obj) {
        ((BatterySaverManager) obj).removeAskSavingModeIfNeeded();
    }
}
