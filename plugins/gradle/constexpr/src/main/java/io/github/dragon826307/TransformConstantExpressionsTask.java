package io.github.dragon826307;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.*;

import java.io.IOException;
import java.nio.file.Path;

public abstract class TransformConstantExpressionsTask extends DefaultTask {
    @InputDirectory
    public abstract DirectoryProperty getClassesDir();

    @Input
    public abstract Property<String> getOwnerClass();

    @Input
    @Optional
    public abstract Property<String> getBootstrapClass();

    @OutputFile
    @Optional
    public abstract RegularFileProperty getSlotMapFile();

    @TaskAction
    public void transform() throws IOException {
//        Path classesDir = getClassesDir().get().getAsFile().toPath();
//        Path slotMapPath = getSlotMapFile().isPresent() ? getSlotMapFile().get().getAsFile().toPath() : null;
//        SlotRewriter rewriter = new SlotRewriter(getOwnerClass().get(), getBootstrapClass().getOrNull());
//        SlotRewriter.Result result = rewriter.rewriteDirectory(classesDir, slotMapPath);
//        getLogger().lifecycle("[ConstantExpression] Rewritten {} call points", result.slotCount());
    }
}
