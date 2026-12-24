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
        return Collectors.collectingAndThen(Collectors.toCollection(() -> new HashSet()), obj -> ImmutableSet.copyOf((Collection) obj));
    }

    public static Collector toImmutableList() {
        return Collectors.collectingAndThen(Collectors.toCollection(() -> new ArrayList()), obj -> ImmutableList.copyOf((Collection) obj));
    }
}
