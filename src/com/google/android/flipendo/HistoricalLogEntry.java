package com.google.android.flipendo;

import com.google.protobuf.GeneratedMessageLite;
import com.google.protobuf.MessageLiteOrBuilder;
import com.google.protobuf.Parser;


public final class HistoricalLogEntry extends GeneratedMessageLite implements MessageLiteOrBuilder {
    private static final HistoricalLogEntry DEFAULT_INSTANCE;
    public static final int DIRECT_BOOT_FIELD_NUMBER = 3;
    private static volatile Parser PARSER = null;
    public static final int POWER_SAVE_MODE_FIELD_NUMBER = 6;
    public static final int SOURCE_FIELD_NUMBER = 4;
    public static final int STATE_FIELD_NUMBER = 2;
    public static final int TIMESTAMP_FIELD_NUMBER = 1;
    public static final int TIMESTAMP_LOCAL_FIELD_NUMBER = 5;
    private int bitField0_;
    private boolean directBoot_;
    private boolean powerSaveMode_;
    private long timestamp_;
    private int state_ = 1;
    private String source_ = "";
    private String timestampLocal_ = "";

    private HistoricalLogEntry() {
    }


    public void setTimestamp(long j) {
        this.bitField0_ |= 1;
        this.timestamp_ = j;
    }

    public boolean hasState() {
        return (this.bitField0_ & 2) != 0;
    }

    public InternalState getState() {
        InternalState internalStateForNumber = InternalState.forNumber(this.state_);
        return internalStateForNumber == null ? InternalState.UNKNOWN : internalStateForNumber;
    }


    public void setState(InternalState internalState) {
        this.state_ = internalState.getNumber();
        this.bitField0_ |= 2;
    }

    public boolean getDirectBoot() {
        return this.directBoot_;
    }


    public void setDirectBoot(boolean z) {
        this.bitField0_ |= 4;
        this.directBoot_ = z;
    }

    public String getSource() {
        return this.source_;
    }


    public void setSource(String str) {
        str.getClass();
        this.bitField0_ |= 8;
        this.source_ = str;
    }

    public String getTimestampLocal() {
        return this.timestampLocal_;
    }


    public void setTimestampLocal(String str) {
        str.getClass();
        this.bitField0_ |= 16;
        this.timestampLocal_ = str;
    }

    public boolean getPowerSaveMode() {
        return this.powerSaveMode_;
    }


    public void setPowerSaveMode(boolean z) {
        this.bitField0_ |= 32;
        this.powerSaveMode_ = z;
    }

    public static Builder newBuilder() {
        return (Builder) DEFAULT_INSTANCE.createBuilder();
    }

    public final class Builder extends GeneratedMessageLite.Builder implements MessageLiteOrBuilder {
        private Builder() {
            super(HistoricalLogEntry.DEFAULT_INSTANCE);
        }

        public Builder setTimestamp(long j) {
            copyOnWrite();
            ((HistoricalLogEntry) this.instance).setTimestamp(j);
            return this;
        }

        public Builder setState(InternalState internalState) {
            copyOnWrite();
            ((HistoricalLogEntry) this.instance).setState(internalState);
            return this;
        }

        public Builder setDirectBoot(boolean z) {
            copyOnWrite();
            ((HistoricalLogEntry) this.instance).setDirectBoot(z);
            return this;
        }

        public Builder setSource(String str) {
            copyOnWrite();
            ((HistoricalLogEntry) this.instance).setSource(str);
            return this;
        }

        public Builder setTimestampLocal(String str) {
            copyOnWrite();
            ((HistoricalLogEntry) this.instance).setTimestampLocal(str);
            return this;
        }

        public Builder setPowerSaveMode(boolean z) {
            copyOnWrite();
            ((HistoricalLogEntry) this.instance).setPowerSaveMode(z);
            return this;
        }
    }

    abstract /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke;

        static {
            int[] iArr = new int[GeneratedMessageLite.MethodToInvoke.values().length];
            $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke = iArr;
            try {
                iArr[GeneratedMessageLite.MethodToInvoke.NEW_MUTABLE_INSTANCE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke[GeneratedMessageLite.MethodToInvoke.NEW_BUILDER.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke[GeneratedMessageLite.MethodToInvoke.BUILD_MESSAGE_INFO.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke[GeneratedMessageLite.MethodToInvoke.GET_DEFAULT_INSTANCE.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke[GeneratedMessageLite.MethodToInvoke.GET_PARSER.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke[GeneratedMessageLite.MethodToInvoke.GET_MEMOIZED_IS_INITIALIZED.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke[GeneratedMessageLite.MethodToInvoke.SET_MEMOIZED_IS_INITIALIZED.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
        }
    }

    @Override // com.google.protobuf.GeneratedMessageLite
    protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke methodToInvoke, Object obj, Object obj2) {
        Parser defaultInstanceBasedParser;
        int i = AnonymousClass1.$SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke[methodToInvoke.ordinal()];
        switch (i) {
            case 1:
                return new HistoricalLogEntry();
            case STATE_FIELD_NUMBER /* 2 */:
                return new Builder();
            case DIRECT_BOOT_FIELD_NUMBER /* 3 */:
                return GeneratedMessageLite.newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0006\u0000\u0001\u0001\u0006\u0006\u0000\u0000\u0000\u0001ဂ\u0000\u0002᠌\u0001\u0003ဇ\u0002\u0004ဈ\u0003\u0005ဈ\u0004\u0006ဇ\u0005", new Object[]{"bitField0_", "timestamp_", "state_", InternalState.internalGetVerifier(), "directBoot_", "source_", "timestampLocal_", "powerSaveMode_"});
            case SOURCE_FIELD_NUMBER /* 4 */:
                return DEFAULT_INSTANCE;
            case TIMESTAMP_LOCAL_FIELD_NUMBER /* 5 */:
                Parser parser = PARSER;
                if (parser != null) {
                    return parser;
                }
                synchronized (HistoricalLogEntry.class) {
                    try {
                        defaultInstanceBasedParser = PARSER;
                        if (defaultInstanceBasedParser == null) {
                            defaultInstanceBasedParser = new GeneratedMessageLite.DefaultInstanceBasedParser(DEFAULT_INSTANCE);
                            PARSER = defaultInstanceBasedParser;
                        }
                    } catch (Throwable th) {
                        throw th;
                    }
                    break;
                }
                return defaultInstanceBasedParser;
            case POWER_SAVE_MODE_FIELD_NUMBER /* 6 */:
                return (byte) 1;
            default:
                throw null;
        }
    }

    static {
        HistoricalLogEntry historicalLogEntry = new HistoricalLogEntry();
        DEFAULT_INSTANCE = historicalLogEntry;
        GeneratedMessageLite.registerDefaultInstance(HistoricalLogEntry.class, historicalLogEntry);
    }

    public static HistoricalLogEntry getDefaultInstance() {
        return DEFAULT_INSTANCE;
    }
}
