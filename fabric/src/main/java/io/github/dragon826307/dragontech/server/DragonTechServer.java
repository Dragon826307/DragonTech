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
        try {
            Method trigger = AutoInitializeManager.class.getDeclaredMethod("trigger", InitializePhase.class, Object[].class);
            trigger.setAccessible(true);
            trigger.invoke(null, InitializePhase.ON_MOD_INIT_DEDICATED_SERVER, ArrayUtils.EMPTY_OBJECT_ARRAY);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }
}
