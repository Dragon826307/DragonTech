package io.github.dragon826307.dragontech.api.command;

import lombok.NonNull;

public final class FlattenedCommandNode extends AbstractFlattenedCommandNode{

    private FlattenedCommandNode(@NonNull String command, @NonNull CommandExecuter executer) {
        super(command, executer);
    }
}
