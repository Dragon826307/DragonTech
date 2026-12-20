package io.github.dragon826307.annotations.processor;

import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.util.TreePath;
import com.sun.source.util.TreePathScanner;
import com.sun.source.util.Trees;
import io.github.dragon826307.annotations.InternalSlotEntry;

import javax.annotation.processing.*;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@SupportedAnnotationTypes("*")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
public final class InternalSlotEntryProcessor extends AbstractProcessor {
    private static final Set<String> SUPPORTED_ANNOTATIONS = Set.of("*");
    private Trees trees;

    @Override
    public synchronized void init(ProcessingEnvironment env) {
        super.init(env);
        trees = Trees.instance(env);
    }
    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.RELEASE_21;
    }
    @Override
    public Set<String> getSupportedAnnotationTypes() {
        return SUPPORTED_ANNOTATIONS;
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        for (Element root : roundEnv.getRootElements()) {
            TreePath path = trees.getPath(root);
            if (path == null) continue;
            new TreePathScanner<Void, Void>() {
                @Override
                public Void visitMethodInvocation(MethodInvocationTree node, Void unused) {
                    Element element = trees.getElement(getCurrentPath());
                    if (element instanceof ExecutableElement method && method.getAnnotationMirrors().stream().anyMatch(a -> a.getAnnotationType().toString().equals(InternalSlotEntry.class.getCanonicalName()))) {
                        trees.printMessage(Diagnostic.Kind.ERROR, "Prohibit explicitly calling or referencing internal slot entries in source code: " + element.getSimpleName(), node, trees.getPath(root).getCompilationUnit());
                    }
                    return super.visitMethodInvocation(node, unused);
                }
            }.scan(path, null);
        }
        return false;
    }
}
