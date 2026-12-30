package io.github.dragon826307.dragontech.server;

import io.github.dragon826307.dragontech.DragonTech;
import io.github.dragon826307.dragontech.api.initialize.AutoInitializeManager;
import io.github.dragon826307.dragontech.api.initialize.InitializePhase;
import net.fabricmc.api.DedicatedServerModInitializer;
import org.apache.commons.lang3.ArrayUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class DragonTechServer implements DedicatedServerModInitializer {
    @Override
    public void onInitializeServer() {
        DragonTech.LOGGER.info("Initializing DragonTech Server...");
        AutoInitializeManager.scanAndRegister();
        AutoInitializeManager.trigger(InitializePhase.ON_MOD_INIT_DEDICATED_SERVER);
    }
}
