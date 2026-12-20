package io.github.dragon826307;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.tasks.TaskProvider;
import org.gradle.api.tasks.compile.JavaCompile;

public class ConstantExpressionPlugin implements Plugin<Project> {
    @Override
    public void apply(Project project) {
        ConstantExpressionExtension ext = project.getExtensions()
                .create("constantExpression", ConstantExpressionExtension.class);

        TaskProvider<TransformConstantExpressionsTask> transformTask = project.getTasks()
                .register("transformConstantExpressions", TransformConstantExpressionsTask.class, task -> {
                    task.setGroup("build");
                    task.setDescription("ConstantExpression.memoize(Supplier) -> memoizeAt(int, Supplier::get)");
                    task.getOwnerClass().set(ext.getOwnerClass());
                    task.getBootstrapClass().set(ext.getBootstrapClass());

                    JavaCompile compileJava = (JavaCompile) project.getTasks().getByName("compileJava");
                    task.dependsOn(compileJava);
                    task.getClassesDir().set(compileJava.getDestinationDirectory());

                    if (ext.getWriteSlotMap().get()) {
                        task.getSlotMapFile().set(
                                project.getLayout().getBuildDirectory()
                                        .file("generated/constexpr/slot-map.tsv")
                        );
                    }
                });
        project.getPlugins().withId("java", p -> {
            project.getTasks().named("classes").configure(t -> t.dependsOn(transformTask));
            project.getTasks().named("jar").configure(t -> t.dependsOn(transformTask));
        });

        project.getPlugins().withId("fabric-loom", p ->
                project.getTasks().named("remapJar").configure(t -> t.dependsOn(transformTask))
        );
    }
}
