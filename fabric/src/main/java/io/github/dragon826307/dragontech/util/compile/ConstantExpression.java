package io.github.dragon826307.dragontech.util.compile;

import io.github.dragon826307.annotations.InternalSlotEntry;
import lombok.NonNull;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.Supplier;

public final class ConstantExpression {
    private static final int DEFAULT_INITIAL_CAPACITY = 64;
    private static final Object LOCK = new Object();
    private static volatile AtomicReferenceArray<Slot<?>> slots = new AtomicReferenceArray<>(DEFAULT_INITIAL_CAPACITY);

    public static <T> T memoize(@NonNull Supplier<T> supplier) {
        return ConstantExpressionFallback.evaluate(-1, supplier);
    }

    @InternalSlotEntry
    @SuppressWarnings("unchecked")
    public static <T> T memoizeAt(int slotId,@NonNull Supplier<T> supplier) {
        if (slotId < 0) {
            throw new IllegalArgumentException("slotId must be non-negative: " + slotId);
        }
        AtomicReferenceArray<Slot<?>> current = slots;
        Slot<T> slot = (slotId < current.length()) ? (Slot<T>) current.get(slotId) : null;
        if (slot == null) {
            slot = getOrCreateSlot(slotId);
        }
        return slot.getOrCompute(supplier);
    }

    @InternalSlotEntry
    public static <T> T memoizeFallback(int slotId,@NonNull Supplier<T> supplier) {
        return ConstantExpressionFallback.evaluate(slotId, supplier);
    }

    static void ensureCapacity(int maxSlotId) {
        if (maxSlotId < 0) {
            throw new IllegalArgumentException("maxSlotId must be non-negative: " + maxSlotId);
        }
        if (maxSlotId < slots.length()) {
            return;
        }
        synchronized (LOCK) {
            growLocked(maxSlotId + 1);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> Slot<T> getOrCreateSlot(int slotId) {
        synchronized (LOCK) {
            if (slotId >= slots.length()) {
                growLocked(slotId + 1);
            }
            Slot<T> existing = (Slot<T>) slots.get(slotId);
            if (existing != null) {
                return existing;
            }
            Slot<T> created = new Slot<>();
            slots.compareAndSet(slotId, null, created);
            return (Slot<T>) slots.get(slotId);
        }
    }

    private static void growLocked(int minCapacity) {
        AtomicReferenceArray<Slot<?>> oldArray = slots;
        int oldCapacity = oldArray.length();
        if (minCapacity <= oldCapacity) {
            return;
        }
        int newCapacity = Math.max(minCapacity, oldCapacity << 1);
        AtomicReferenceArray<Slot<?>> newArray = new AtomicReferenceArray<>(newCapacity);
        for (int i = 0; i < oldCapacity; i++) {
            Slot<?> slot = oldArray.get(i);
            if (slot != null) {
                newArray.set(i, slot);
            }
        }
        slots = newArray;
    }
    
    private static final class Slot<T> {
        private volatile T value;
        T getOrCompute(Supplier<T> supplier) {
            T cached = this.value;
            if (cached != null) {
                return cached;
            }
            synchronized (this) {
                cached = this.value;
                if (cached == null) {
                    @NonNull T computed = supplier.get();
                    this.value = computed;
                    cached = computed;
                }
                return cached;
            }
        }
    }
}
