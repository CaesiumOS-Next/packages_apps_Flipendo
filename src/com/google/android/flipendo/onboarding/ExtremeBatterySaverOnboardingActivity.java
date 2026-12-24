package com.google.android.flipendo.onboarding;

import android.content.Context;
import android.content.Intent;
import android.hardware.google.pixel.vendor.PixelAtoms$FlipendoUIElementAction$Action;
import android.hardware.google.pixel.vendor.PixelAtoms$FlipendoUIElementAction$UIElement;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import androidx.activity.OnBackPressedCallback;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import com.android.settingslib.fuelgauge.BatterySaverUtils;
import com.android.settingslib.widget.SettingsThemeHelper;
import com.google.android.flipendo.BatterySaverManager;
import com.google.android.flipendo.R;
import com.google.android.flipendo.logging.WestworldLogger;
import com.google.android.flipendo.settings.AllowedAppListFragment;
import com.google.android.flipendo.settings.AllowedAppListProfileSelectFragment;
import com.google.android.flipendo.utils.AllowedAppsUtils;
import com.google.android.setupcompat.template.FooterBarMixin;
import com.google.android.setupcompat.template.FooterButton;
import com.google.android.setupdesign.GlifPreferenceLayout;
import com.google.android.setupdesign.util.ThemeHelper;
import java.util.function.Consumer;


public class ExtremeBatterySaverOnboardingActivity extends FragmentActivity {
    private final OnBackPressedCallback mOnBackPressedCallback = new OnBackPressedCallback(true) { // from class: com.google.android.flipendo.onboarding.ExtremeBatterySaverOnboardingActivity.1
        @Override // androidx.activity.OnBackPressedCallback
        public void handleOnBackPressed() {
            ExtremeBatterySaverOnboardingActivity.this.sendBroadcast(ExtremeBatterySaverOnboardingActivity.getStartSaverConfirmationIntent(), "com.google.android.flipendo.START_SAVER_CONFIRMATION");
            WestworldLogger.logFlipendoUIElementAction(PixelAtoms$FlipendoUIElementAction$UIElement.ONBOARDING_ALLOW_APPS, PixelAtoms$FlipendoUIElementAction$Action.CANCEL_CLICKED);
            setEnabled(false);
            ExtremeBatterySaverOnboardingActivity.this.getOnBackPressedDispatcher().onBackPressed();
        }
    };

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        applyTheme();
        setContentView(R.layout.base_settings_activity);
        if (bundle == null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.settings_activity_fragment_container, getTargetFragment()).commitNow();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        setUpActionButton();
    }


    public static Intent getStartSaverConfirmationIntent() {
        return new Intent("FLIPENDO.startSaverConfirmation").setFlags(268435456).setPackage("com.android.systemui");
    }

    private void setBatterySaverConfirmationAcknowledged() {
        Settings.Secure.putInt(getApplicationContext().getContentResolver(), "low_power_warning_acknowledged", 1);
        Settings.Secure.putInt(getApplicationContext().getContentResolver(), "extra_low_power_warning_acknowledged", 1);
    }

    private void applyTheme() {
        Context applicationContext = getApplicationContext();
        if (!ThemeHelper.trySetSuwTheme(this)) {
            setTheme(ThemeHelper.getSuwDefaultTheme(applicationContext));
            ThemeHelper.trySetDynamicColor(this);
        }
        setTheme(SettingsThemeHelper.isExpressiveTheme(applicationContext) ? R.style.FlipendoOnboardingTheme_Expressive : R.style.FlipendoOnboardingTheme);
    }

    private FooterButton getPrimaryButton() {
        return new FooterButton.Builder(getApplicationContext()).setText(getString(R.string.onboarding_dialog_button_enable)).setListener(new View.OnClickListener() { // from class: com.google.android.flipendo.onboarding.ExtremeBatterySaverOnboardingActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ExtremeBatterySaverOnboardingActivity.this.onPrimaryButtonClick(view);
            }
        }).setButtonType(4).build();
    }


    public void onPrimaryButtonClick(View view) {
        AsyncTask.execute(new Runnable() { // from class: com.google.android.flipendo.onboarding.ExtremeBatterySaverOnboardingActivity$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                ExtremeBatterySaverOnboardingActivity.this.lambda$onPrimaryButtonClick$1();
            }
        });
        finish();
    }


    public /* synthetic */ void lambda$onPrimaryButtonClick$1() {
        BatterySaverManager.getInstance(getApplicationContext()).ifPresent(new Consumer() { // from class: com.google.android.flipendo.onboarding.ExtremeBatterySaverOnboardingActivity$$ExternalSyntheticLambda3
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((BatterySaverManager) obj).updateFlipendoMode(1);
            }
        });
        BatterySaverUtils.setPowerSaveMode(getApplicationContext(), true, false, 1);
        setBatterySaverConfirmationAcknowledged();
        WestworldLogger.logFlipendoUIElementAction(PixelAtoms$FlipendoUIElementAction$UIElement.ONBOARDING_ALLOW_APPS, PixelAtoms$FlipendoUIElementAction$Action.TURN_ON_CLICKED);
    }

    private void setUpActionButton() {
        GlifPreferenceLayout glifPreferenceLayout = (GlifPreferenceLayout) findViewById(android.R.id.list_container);
        ((FooterBarMixin) glifPreferenceLayout.getMixin(FooterBarMixin.class)).setPrimaryButton(getPrimaryButton());
        getOnBackPressedDispatcher().addCallback(this.mOnBackPressedCallback);
        if (ThemeHelper.shouldApplyGlifExpressiveStyle(getApplicationContext())) {
            return;
        }
        ((FooterBarMixin) glifPreferenceLayout.getMixin(FooterBarMixin.class)).setSecondaryButton(new FooterButton.Builder(getApplicationContext()).setText(getString(R.string.onboarding_dialog_button_back)).setListener(new View.OnClickListener() { // from class: com.google.android.flipendo.onboarding.ExtremeBatterySaverOnboardingActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ExtremeBatterySaverOnboardingActivity.this.lambda$setUpActionButton$2(view);
            }
        }).setButtonType(2).build());
    }


    public /* synthetic */ void lambda$setUpActionButton$2(View view) {
        getOnBackPressedDispatcher().onBackPressed();
    }

    private Fragment getTargetFragment() {
        if (AllowedAppsUtils.isWorkProfileTabEnable(getApplicationContext())) {
            return new AllowedAppListProfileSelectFragment();
        }
        return new AllowedAppListFragment();
    }
}
