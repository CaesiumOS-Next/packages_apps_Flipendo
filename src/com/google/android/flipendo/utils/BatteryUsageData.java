package com.google.android.flipendo.utils;


public final class BatteryUsageData {
    public final long mBackgroundUsageTimeInMs;
    public final long mForegroundUsageTimeInMs;
    public final String mPackageName;
    public final double mUsagePercentage;
    public final long mUserId;

    public BatteryUsageData(long j, String str, double d, long j2, long j3) {
        this.mUserId = j;
        this.mPackageName = str;
        this.mUsagePercentage = d;
        this.mForegroundUsageTimeInMs = j2;
        this.mBackgroundUsageTimeInMs = j3;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("BatteryUsageData {");
        sb.append("\n\tuserId=" + this.mUserId);
        sb.append("\n\tpackageName=" + this.mPackageName);
        sb.append("\n\tusagePercentage=" + this.mUsagePercentage);
        sb.append("\n\tforegroundUsageTimeInMs=" + this.mForegroundUsageTimeInMs);
        sb.append("\n\tbackgroundUsageTimeInMs=" + this.mBackgroundUsageTimeInMs);
        sb.append("}");
        return sb.toString();
    }
}
