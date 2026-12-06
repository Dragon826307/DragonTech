package io.github.dragon826307.dragontech.mixin;

import com.mojang.brigadier.builder.ArgumentBuilder;
import io.github.dragon826307.dragontech.functions.microtick.mixin_int.InstantCommandBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = ArgumentBuilder.class)
public abstract class ArgumentBuilderMixin implements InstantCommandBuilder {
    @Unique
    private int flags = 0;

    @Override
    public void dragontech$setSingleFlag(int flag, boolean bl) {
        flags = (flags | flag) & (bl ? -1 : ~flag);
    }

    @Override
    public int dragontech$getFlags() {
        return flags;
    }
}
