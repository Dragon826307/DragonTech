package io.github.dragon826307.dragontech.classrewriter.constexpr;

import io.github.dragon826307.annotations.InternalSlotEntry;
import io.netty.util.collection.IntObjectHashMap;
import lombok.NonNull;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public final class ConstantExpression {
    private static final IntObjectHashMap<Object> CACHE = new IntObjectHashMap<>();
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger();

    @SourceEntry
    public static <T> T memoize(@NonNull Supplier<T> supplier) {
        T result = Objects.requireNonNull(supplier.get(), "supplier returned null");
        Class<?> clazz = supplier.getClass();
        if (!clazz.isSynthetic() && clazz.getDeclaredFields().length == 0) {
            CACHE.put(ID_GENERATOR.getAndIncrement(), result);

        }
        return result;
    }

    @RunTimeEntry
    @InternalSlotEntry
    public static Object memoizeAt(int slotId) {
        return CACHE.get(slotId);
    }
}