package io.github.dragon826307.dragontech.api.command;

import lombok.Getter;
import lombok.NonNull;

public abstract class AbstractFlattenedCommandNode {

    protected AbstractFlattenedCommandNode(@NonNull String command,@NonNull CommandExecuter executer) {
        this.command = command.split(" ");
        this.executer = executer;
    }

    public interface CommandExecuter {
        int execute();
    }
    @Getter
    private final String[] command;
    @Getter
    private final CommandExecuter executer;

}
