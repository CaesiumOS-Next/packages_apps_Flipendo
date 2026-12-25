package com.google.android.flipendo.logging;

/** Local stand-in for the atom enums that callers pass to WestworldLogger. */
public final class PixelAtoms {
    public static final class FlipendoAppUnsuspended {
        public enum Type { UNSUSPENDED, KEPT_UNPAUSED_FOR_SESSION }
    }

    public static final class FlipendoWorkProfileTurnedOff {
        public enum Type { RIGHT_AWAY, AFTER_DELAY, MANUALLY }
    }

    public static final class FlipendoUIElementAction {
        public enum UIElement { ONBOARDING_ALLOW_APPS, NOTIFICATION_SETTINGS_UPDATE, NOTIFICATION_WORK_PROFILE_SUSPENSION }
        public enum Action { CANCEL_CLICKED, TURN_ON_CLICKED, SHOWN, KEEP_UNPAUSED_CLICKED }
    }
}
