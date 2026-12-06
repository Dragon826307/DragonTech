package io.github.dragon826307.dragontech.annotations.processor;

import com.sun.source.tree.MemberReferenceTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.util.TreePathScanner;
import com.sun.source.util.Trees;
import io.github.dragon826307.dragontech.annotations.InternalSlotEntry;

import javax.annotation.processing.*;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic;
import java.util.Set;

@SupportedAnnotationTypes("*")
@SupportedSourceVersion(SourceVersion.RELEASE_17)
public final class InternalSlotEntryProcessor extends AbstractProcessor {
    private Trees trees;
    @Override
    public synchronized void init(ProcessingEnvironment processingEnv) {
        super.init(processingEnv);
        this.trees = Trees.instance(processingEnv);
    }
    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        if (roundEnv.processingOver() || trees == null) {
            return false;
        }
        TreePathScanner<Void, Void> scanner = new TreePathScanner<>(){
            @Override
            public Void visitMethodInvocation(MethodInvocationTree node, Void unused) {
                checkForbiddenElement(trees.getElement(getCurrentPath()), node);
                return super.visitMethodInvocation(node, unused);
            }
            @Override
            public Void visitMemberReference(MemberReferenceTree node, Void unused) {
                checkForbiddenElement(trees.getElement(getCurrentPath()), node);
                return super.visitMemberReference(node, unused);
            }
            private void checkForbiddenElement(Element target, com.sun.source.tree.Tree tree) {
                if (target != null && target.getAnnotation(InternalSlotEntry.class) != null) {
                    processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR, "Prohibit explicitly calling or referencing internal slot entries in source code '" + target.getSimpleName(), trees.getElement(getCurrentPath().getParentPath()) != null ? trees.getElement(getCurrentPath().getParentPath()) : target
                    );
                }
            }
        };
        for (Element root : roundEnv.getRootElements()) {
            var path = trees.getPath(root);
            if (path != null) {
                scanner.scan(path, null);
            }
        }
        return false;
    }
}
