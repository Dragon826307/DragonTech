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
import java.util.Set;

@SupportedAnnotationTypes("*")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
public final class InternalSlotEntryProcessor extends AbstractProcessor {
    private Trees trees;

    @Override
    public synchronized void init(ProcessingEnvironment env) {
        super.init(env);
        try {
            this.trees = Trees.instance(processingEnv);
        } catch (IllegalArgumentException e) {
            processingEnv.getMessager().printMessage(Diagnostic.Kind.WARNING, "InternalSlotEntryProcessor requires javac Trees API; call-site checks skipped.");
        }
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        if (trees == null || roundEnv.processingOver()) return false;
        TreePathScanner<Void, Void> scanner = new TreePathScanner<>() {
            @Override
            public Void visitMethodInvocation(MethodInvocationTree node, Void unused) {
                TreePath path = getCurrentPath();
                Element element = trees.getElement(path);
                if (element instanceof ExecutableElement method
                        && method.getAnnotation(InternalSlotEntry.class) != null) {
                    trees.printMessage(Diagnostic.Kind.ERROR, "Prohibit explicitly calling or referencing internal slot entries in source code: " + element.getSimpleName(), node, path.getCompilationUnit());
                }
                return super.visitMethodInvocation(node, unused);
            }
        };
        for (Element root : roundEnv.getRootElements()) {
            TreePath rootPath = trees.getPath(root);
            if (rootPath != null) {
                scanner.scan(rootPath, null);
            }
        }
        return false;
    }
}
