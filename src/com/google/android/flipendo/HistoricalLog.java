package com.google.android.flipendo;

import com.google.protobuf.GeneratedMessageLite;
import com.google.protobuf.Internal;
import com.google.protobuf.MessageLiteOrBuilder;
import com.google.protobuf.Parser;
import java.util.List;


public final class HistoricalLog extends GeneratedMessageLite implements MessageLiteOrBuilder {
    private static final HistoricalLog DEFAULT_INSTANCE;
    public static final int LOG_ENTRY_FIELD_NUMBER = 1;
    private static volatile Parser PARSER;
    private Internal.ProtobufList logEntry_ = GeneratedMessageLite.emptyProtobufList();

    private HistoricalLog() {
    }

    public List getLogEntryList() {
        return this.logEntry_;
    }

    public int getLogEntryCount() {
        return this.logEntry_.size();
    }

    private void ensureLogEntryIsMutable() {
        Internal.ProtobufList protobufList = this.logEntry_;
        if (protobufList.isModifiable()) {
            return;
        }
        this.logEntry_ = GeneratedMessageLite.mutableCopy(protobufList);
    }


    public void addLogEntry(HistoricalLogEntry historicalLogEntry) {
        historicalLogEntry.getClass();
        ensureLogEntryIsMutable();
        this.logEntry_.add(historicalLogEntry);
    }


    public void removeLogEntry(int i) {
        ensureLogEntryIsMutable();
        this.logEntry_.remove(i);
    }

    public final class Builder extends GeneratedMessageLite.Builder implements MessageLiteOrBuilder {
        private Builder() {
            super(HistoricalLog.DEFAULT_INSTANCE);
        }

        public Builder addLogEntry(HistoricalLogEntry historicalLogEntry) {
            copyOnWrite();
            ((HistoricalLog) this.instance).addLogEntry(historicalLogEntry);
            return this;
        }

        public Builder removeLogEntry(int i) {
            copyOnWrite();
            ((HistoricalLog) this.instance).removeLogEntry(i);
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
                return new HistoricalLog();
            case HistoricalLogEntry.STATE_FIELD_NUMBER /* 2 */:
                return new Builder();
            case HistoricalLogEntry.DIRECT_BOOT_FIELD_NUMBER /* 3 */:
                return GeneratedMessageLite.newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0000\u0001\u0001\u0001\u0000\u0001\u0000\u0001\u001b", new Object[]{"logEntry_", HistoricalLogEntry.class});
            case HistoricalLogEntry.SOURCE_FIELD_NUMBER /* 4 */:
                return DEFAULT_INSTANCE;
            case HistoricalLogEntry.TIMESTAMP_LOCAL_FIELD_NUMBER /* 5 */:
                Parser parser = PARSER;
                if (parser != null) {
                    return parser;
                }
                synchronized (HistoricalLog.class) {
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
            case HistoricalLogEntry.POWER_SAVE_MODE_FIELD_NUMBER /* 6 */:
                return (byte) 1;
            default:
                throw null;
        }
    }

    static {
        HistoricalLog historicalLog = new HistoricalLog();
        DEFAULT_INSTANCE = historicalLog;
        GeneratedMessageLite.registerDefaultInstance(HistoricalLog.class, historicalLog);
    }

    public static HistoricalLog getDefaultInstance() {
        return DEFAULT_INSTANCE;
    }
}
