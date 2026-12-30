package io.github.dragon826307.dragontech.classrewriter.constexpr;

import io.github.dragon826307.dragontech.api.initialize.AutoInitialize;
import io.github.dragon826307.dragontech.api.initialize.InitializePhase;
import io.github.dragon826307.dragontech.classrewriter.ClassVisitorHandler;
import org.objectweb.asm.*;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;

public final class CallSiteRewriter extends ClassVisitor {
    static {
        Method oldMethod = null;
        Method newMethod = null;
        for (Method m : ConstantExpression.class.getDeclaredMethods()) {
            if (m.isAnnotationPresent(SourceEntry.class)) {
                if (oldMethod != null) throw new IllegalStateException("Duplicate @SourceEntry annotation");
                oldMethod = m;
            }
            if (m.isAnnotationPresent(RunTimeEntry.class)) {
                if (newMethod != null) throw new IllegalStateException("Duplicate @RunTimeEntry annotation");
                newMethod = m;
            }
        }
        if (oldMethod == null || newMethod == null) throw new IllegalStateException("Miss @SourceEntry annotation or @RunTimeEntry annotation");
        OLD_METHOD_NAME = oldMethod.getName();
        OLD_METHOD_DESC = Type.getMethodDescriptor(oldMethod);
        NEW_METHOD_NAME = newMethod.getName();
        NEW_METHOD_DESC = Type.getMethodDescriptor(newMethod);
    }

    private static final AtomicInteger ID_GENERATOR = new AtomicInteger();
    private static final String OLD_METHOD_NAME;
    private static final String OLD_METHOD_DESC;
    private static final String NEW_METHOD_NAME;
    private static final String NEW_METHOD_DESC;
    private static final String TARGET_CLASS_NAME = ConstantExpression.class.getTypeName();

    @AutoInitialize(phase = InitializePhase.CLASS_REWRITER_INITIALIZATION)
    private static void init() {
        ClassVisitorHandler.registerClassVisitor(CallSiteRewriter::new, ClassWriter.COMPUTE_FRAMES, ClassReader.SKIP_DEBUG, CallSiteRewriter.class);
    }

    private CallSiteRewriter(ClassVisitor cv) {
        super(Opcodes.ASM9, cv);
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
        MethodVisitor mv = super.visitMethod(access, name, desc, signature, exceptions);
        if (mv == null || "<init>".equals(name) || "<clinit>".equals(name)) {
            return mv;
        }

        return new MethodVisitor(Opcodes.ASM9, mv) {
           @Override
           public void visitMethodInsn(int opcode, String owner, String name, String desc, boolean itf) {
               if (opcode == Opcodes.INVOKESTATIC && TARGET_CLASS_NAME.equals(owner) && OLD_METHOD_NAME.equals(name) && OLD_METHOD_DESC.equals(desc)) {
                   super.visitTypeInsn(Opcodes.CHECKCAST, Integer.class.getPackageName().replace(".","/"));
                   super.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Integer.class.getPackageName().replace(".","/"), "intValue", "()I", false);
                   super.visitMethodInsn(Opcodes.INVOKESTATIC, TARGET_CLASS_NAME, NEW_METHOD_NAME, NEW_METHOD_DESC, false);
                   return;
               }
               super.visitMethodInsn(opcode, owner, name, desc, itf);
           }
        };
    }
}
