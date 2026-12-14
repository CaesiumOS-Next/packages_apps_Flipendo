package com.google.android.flipendo.api_wrapper;

import android.view.Display;

public interface DisplayManagerWrapper {
    void disableConnectedDisplay(int i);

    Display[] getDisplays();
}
