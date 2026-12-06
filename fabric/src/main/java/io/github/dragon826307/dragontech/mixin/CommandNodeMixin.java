package io.github.dragon826307.dragontech.mixin;

import com.mojang.brigadier.tree.CommandNode;
import io.github.dragon826307.dragontech.functions.microtick.mixin_int.InstantCommandNode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = CommandNode.class)
public class CommandNodeMixin implements InstantCommandNode {
    @Unique
    private int flags = 0;

    @Override
    public void dragontech$setFlags(int flags) {
        this.flags = flags;
    }

    @Override
    public int dragontech$getFlags() {
        return flags;
    }
}
