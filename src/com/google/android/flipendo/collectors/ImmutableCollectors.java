package com.google.android.flipendo.collectors;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;


public abstract class ImmutableCollectors {
    public static Collector toImmutableSet() {
        return Collectors.collectingAndThen(Collectors.toCollection(new Supplier() { // from class: com.google.android.flipendo.collectors.ImmutableCollectors$$ExternalSyntheticLambda0
            @Override // java.util.function.Supplier
            public final Object get() {
                return new HashSet();
            }
        }), new Function() { // from class: com.google.android.flipendo.collectors.ImmutableCollectors$$ExternalSyntheticLambda1
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ImmutableSet.copyOf((Collection) obj);
            }
        });
    }

    public static Collector toImmutableList() {
        return Collectors.collectingAndThen(Collectors.toCollection(new Supplier() { // from class: com.google.android.flipendo.collectors.ImmutableCollectors$$ExternalSyntheticLambda2
            @Override // java.util.function.Supplier
            public final Object get() {
                return new ArrayList();
            }
        }), new Function() { // from class: com.google.android.flipendo.collectors.ImmutableCollectors$$ExternalSyntheticLambda3
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ImmutableList.copyOf((Collection) obj);
            }
        });
    }
}
