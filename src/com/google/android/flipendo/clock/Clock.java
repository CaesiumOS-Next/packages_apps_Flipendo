package com.google.android.flipendo.clock;

import android.os.SystemClock;


public interface Clock {
    public static final Clock SYSTEM = new Clock() { // from class: com.google.android.flipendo.clock.Clock.1
        @Override // com.google.android.flipendo.clock.Clock
        public long currentTimeMillis() {
            return System.currentTimeMillis();
        }

        @Override // com.google.android.flipendo.clock.Clock
        public long elapsedRealtime() {
            return SystemClock.elapsedRealtime();
        }
    };

    long currentTimeMillis();

    long elapsedRealtime();
}
