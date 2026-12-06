package io.github.dragon826307.dragontech.client.config;

import io.github.dragon826307.dragontech.api.initialize.AutoInitialize;
import io.github.dragon826307.dragontech.api.initialize.InitializePhase;
import io.github.dragon826307.dragontech.api.initialize.Location;
import io.github.dragon826307.dragontech.api.config.ConfigBuildHelper;
import io.github.dragon826307.dragontech.api.config.ConfigBuilder;
import io.github.dragon826307.dragontech.api.config.ConfigProject;

public final class ClientConfigProjects {
    @AutoInitialize(phase = InitializePhase.ON_MOD_INIT_CLIENT,priority = @Location(provideTo = ClientConfigProjectManager.class))
    private static void init(){}
    public static final ConfigProject.Client<Boolean> ALLOW_ILLEGAL_CHAT_CHARACTER = ConfigProject.Client.register(new ConfigProject.Client<>(ConfigBuilder.CommonConfigBuilder.create("EnhancedChat:allow_illegal_character", Boolean.class, false, ConfigBuildHelper.BOOLEAN_PARSER).setSuggestionsSupplier(ConfigBuildHelper.BOOLEAN_SUGGESTIONS)));
}
