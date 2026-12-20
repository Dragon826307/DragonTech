package io.github.dragon826307.dragontech.util.compile;

import io.github.dragon826307.dragontech.DragonTech;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class ConstantExpressionFallback {
    private static final Set<Integer> WARNED_SLOTS = ConcurrentHashMap.newKeySet();
    private static final StackWalker STACK_WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    public static <T> @NonNull T evaluate(int slotId, Supplier<T> supplier) {
        if (WARNED_SLOTS.add(slotId)) {
            DragonTech.LOGGER.warn("ConstantExpression: Slot {} captures runtime context; bypassing global cache.\n {}", slotId, STACK_WALKER.walk(stackFrameStream -> stackFrameStream.filter(stackFrame -> !stackFrame.getClassName().startsWith(ConstantExpressionFallback.class.getName())).findFirst().map(StackWalker.StackFrame::toStackTraceElement).orElse(null)));
        }
        return Objects.requireNonNull(supplier.get());
    }

}
