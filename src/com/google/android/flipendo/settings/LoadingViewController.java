package com.google.android.flipendo.settings;

import android.os.Handler;
import android.os.Looper;
import android.view.View;


class LoadingViewController {
    private final View mContentView;
    private final View mLoadingView;
    private final Handler mMainHandler = new Handler(Looper.getMainLooper());
    private final Runnable mShowLoadingContainerRunnable = new Runnable() { // from class: com.google.android.flipendo.settings.LoadingViewController$$ExternalSyntheticLambda0
        @Override // java.lang.Runnable
        public final void run() {
            LoadingViewController.this.showLoadingView();
        }
    };

    LoadingViewController(View view, View view2) {
        this.mLoadingView = view;
        this.mContentView = view2;
    }

    void showContent() {
        this.mMainHandler.removeCallbacks(this.mShowLoadingContainerRunnable);
        handleLoadingContainer(true);
    }

    boolean isContentReady() {
        return this.mContentView.getVisibility() != 0;
    }

    void showLoadingView() {
        handleLoadingContainer(false);
    }

    void showLoadingViewDelayed() {
        this.mMainHandler.postDelayed(this.mShowLoadingContainerRunnable, 100L);
    }

    private void handleLoadingContainer(boolean z) {
        this.mLoadingView.clearAnimation();
        this.mLoadingView.setVisibility(!z ? 0 : 8);
        this.mContentView.clearAnimation();
        this.mContentView.setVisibility(z ? 0 : 8);
    }
}
