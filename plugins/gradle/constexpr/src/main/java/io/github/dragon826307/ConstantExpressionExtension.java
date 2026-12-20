package io.github.dragon826307;

import org.gradle.api.provider.Property;

public abstract class ConstantExpressionExtension {
    public abstract Property<String> getBootstrapClass();
    public abstract Property<String> getOwnerClass();
    public abstract Property<Boolean> getWriteSlotMap();
    public ConstantExpressionExtension() {
        getOwnerClass().convention(ConstantExpressionExtension.class.getName());
        getWriteSlotMap().convention(true);
    }
}
