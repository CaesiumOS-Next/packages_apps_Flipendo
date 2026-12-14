package com.google.android.flipendo;

import com.google.protobuf.Internal;


public enum InternalState implements Internal.EnumLite {
    UNKNOWN(1),
    ENABLED(2),
    DISABLED(3);

    private static final Internal.EnumLiteMap internalValueMap = new Internal.EnumLiteMap() { // from class: com.google.android.flipendo.InternalState.1
    };
    private final int value;

    public final int getNumber() {
        return this.value;
    }

    public static InternalState forNumber(int i) {
        if (i == 1) {
            return UNKNOWN;
        }
        if (i == 2) {
            return ENABLED;
        }
        if (i != 3) {
            return null;
        }
        return DISABLED;
    }

    public static Internal.EnumVerifier internalGetVerifier() {
        return InternalStateVerifier.INSTANCE;
    }

    final class InternalStateVerifier implements Internal.EnumVerifier {
        static final Internal.EnumVerifier INSTANCE = new InternalStateVerifier();

        private InternalStateVerifier() {
        }

        @Override // com.google.protobuf.Internal.EnumVerifier
        public boolean isInRange(int i) {
            return InternalState.forNumber(i) != null;
        }
    }

    InternalState(int i) {
        this.value = i;
    }
}
