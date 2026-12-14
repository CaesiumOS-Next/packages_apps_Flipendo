package com.google.android.flipendo.api_wrapper;

import android.hardware.display.DisplayManager;
import android.view.Display;

public final class DisplayManagerWrapperImpl implements DisplayManagerWrapper {
    private final DisplayManager displayManager;

    public DisplayManagerWrapperImpl(DisplayManager displayManager) {
        displayManager.getClass();
        this.displayManager = displayManager;
    }

    @Override // com.google.android.flipendo.api_wrapper.DisplayManagerWrapper
    public void disableConnectedDisplay(int i) {
        this.displayManager.disableConnectedDisplay(i);
    }

    @Override // com.google.android.flipendo.api_wrapper.DisplayManagerWrapper
    public Display[] getDisplays() {
        Display[] displays = this.displayManager.getDisplays();
        displays.getClass();
        return displays;
    }
}
