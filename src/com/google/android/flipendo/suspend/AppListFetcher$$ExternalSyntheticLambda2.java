package com.google.android.flipendo.suspend;

import java.util.function.Predicate;

public final /* synthetic */ class AppListFetcher$$ExternalSyntheticLambda2 implements Predicate {
    public final /* synthetic */ AppListFetcher f$0;

    public /* synthetic */ AppListFetcher$$ExternalSyntheticLambda2(AppListFetcher appListFetcher) {
        this.f$0 = appListFetcher;
    }

    @Override
    public final boolean test(Object obj) {
        return this.f$0.shouldSuspendPackage((String) obj);
    }
}
