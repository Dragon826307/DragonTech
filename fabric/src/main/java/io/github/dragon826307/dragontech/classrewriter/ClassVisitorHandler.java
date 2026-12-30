package io.github.dragon826307.dragontech.classrewriter;

import io.github.dragon826307.dragontech.DragonTech;
import io.github.dragon826307.dragontech.api.initialize.AutoInitialize;
import io.github.dragon826307.dragontech.api.initialize.InitializePhase;
import io.github.dragon826307.dragontech.api.initialize.Location;
import lombok.*;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;

import java.lang.instrument.ClassDefinition;
import java.lang.instrument.Instrumentation;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public final class ClassVisitorHandler {
    @AutoInitialize(phase = InitializePhase.ON_MOD_INIT_MAIN, priority = @Location(priority = Integer.MIN_VALUE))
    private static void freezeRegister() {
        FREEZE_REGISTER = true;
        DragonTech.LOGGER.info("[ClassVisitorHandler] freeze register");
    }
    private static final Map<String, Visitor<?>> CLASS_VISITORS = new HashMap<>();
    private static final StackWalker STACK_WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    private static volatile boolean FREEZE_REGISTER = false;
    /**
     * @param flags {@link ClassWriter} flags
     * @param parsingOptions {@link ClassReader} parsing options
     */
    public static <T extends ClassVisitor> void registerClassVisitor(Function<ClassVisitor, T> classVisitor, int flags, int parsingOptions, Class<T> clazz) {
        if (FREEZE_REGISTER) throw new IllegalStateException("Register has been frozen");
        if (CLASS_VISITORS.put(clazz.getTypeName(), new Visitor<>(classVisitor, flags, parsingOptions)) != null) throw new IllegalStateException("Duplicate classVisitor");
    }
    @SneakyThrows
    @SuppressWarnings("unchecked")
    public static <T extends ClassVisitor> void redefine(Class<?> target, Class<T> processer) {
        if (!FREEZE_REGISTER) throw new IllegalStateException("Register hasn't been frozen");
        if (CLASS_VISITORS.isEmpty()) return;
        Visitor<T> visitor = Objects.requireNonNull((Visitor<T>) CLASS_VISITORS.get(processer.getTypeName()));
        ClassReader cr = new ClassReader(target.getTypeName());
        ClassWriter cw = new ClassWriter(cr, visitor.flags);
        ClassVisitor cv = visitor.classVisitorGetter.apply(cw);
        cr.accept(cv, visitor.parsingOptions);
        Instrumentation inst = ReplaceAgent.getInstrumentation();
        if (inst == null) throw new IllegalStateException("Instrumentation has not been initialized, please load agent at first.");
        byte[] modified = cw.toByteArray();
        ClassDefinition cd = new ClassDefinition(target, modified);
        inst.redefineClasses(cd);
    }
    public static Class<?> getCallerClassInCurrentMethod() {
        return STACK_WALKER.walk(stackFrameStream -> stackFrameStream.skip(2).findFirst()).map(StackWalker.StackFrame::getDeclaringClass).orElseThrow();
    }
    private static final class ReplaceAgent {
        private static Instrumentation instrumentation = null;
        public static void premain(String agentArgs, Instrumentation inst) {
            init(inst);
        }
        public static void agentmain(String agentArgs, Instrumentation inst) {
            init(inst);
        }
        private static void init(Instrumentation inst) {
            instrumentation = inst;
            DragonTech.LOGGER.info("[Agent] Instrumentation initialized");
        }
        private static Instrumentation getInstrumentation() {
            return instrumentation;
        }
    }
    private record Visitor<T extends ClassVisitor>(Function<ClassVisitor, T> classVisitorGetter, int flags, int parsingOptions) {}
}
