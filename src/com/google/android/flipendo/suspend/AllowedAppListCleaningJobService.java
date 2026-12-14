package com.google.android.flipendo.suspend;

import android.app.job.JobParameters;
import android.app.job.JobService;
import android.util.Log;


public final class AllowedAppListCleaningJobService extends JobService {
    @Override // android.app.job.JobService
    public boolean onStopJob(JobParameters jobParameters) {
        return false;
    }

    @Override // android.app.job.JobService
    public boolean onStartJob(JobParameters jobParameters) {
        Log.i("CleaningJobSvc", "cleaning allowed app list");
        AllowedAppListManager.getInstance(getApplicationContext()).removePackagesNotPresentOnDevice();
        return false;
    }
}
