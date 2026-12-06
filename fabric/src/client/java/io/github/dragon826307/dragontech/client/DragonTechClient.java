package io.github.dragon826307.dragontech.client;

import io.github.dragon826307.dragontech.DragonTech;
import io.github.dragon826307.dragontech.api.initialize.AutoInitializeManager;
import io.github.dragon826307.dragontech.api.initialize.InitializePhase;
import io.github.dragon826307.dragontech.client.render.RenderManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.ObserverBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import org.apache.commons.lang3.ArrayUtils;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class DragonTechClient implements ClientModInitializer {
    public static long windowHandle = 114514;
    public static boolean serverHadDragonTech = false;
	@Override
	public void onInitializeClient() {
        DragonTech.LOGGER.info("Initializing DragonTech Client...");
        try {
            Method scanAndRegister = AutoInitializeManager.class.getDeclaredMethod("scanAndRegister");
            scanAndRegister.setAccessible(true);
            scanAndRegister.invoke(null);
            Method trigger = AutoInitializeManager.class.getDeclaredMethod("trigger", InitializePhase.class, Object[].class);
            trigger.setAccessible(true);
            trigger.invoke(null, InitializePhase.ON_MOD_INIT_CLIENT, ArrayUtils.EMPTY_OBJECT_ARRAY);
            ClientLifecycleEvents.CLIENT_STARTED.register((client) -> {
                try {
                    trigger.invoke(null, InitializePhase.ON_CLIENT_STARTED, ArrayUtils.toArray(client));
                } catch (IllegalAccessException | InvocationTargetException e) {
                    throw new ExceptionInInitializerError(e);
                }
            });
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new ExceptionInInitializerError(e);
        }
        KeyBinding openMenuKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding("dragontech.key.open_menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, KeyBinding.Category.create(Identifier.of(DragonTech.MOD_ID, DragonTech.MOD_ID))));
        ClientTickEvents.END_CLIENT_TICK.register(minecraftClient -> {
            if (windowHandle == 114514) {
                windowHandle = MinecraftClient.getInstance().getWindow().getHandle();
            }
            while (openMenuKeyBinding.wasPressed()) {
                //TODO
                RenderManager.Render3DBoxTask(114, 0,0,0,2,2,2).setRainbow(false).setLifetimeMs(5000).setColor(0x8000FFFF);
                RenderManager.Render3DBoxTask(514, 4,0,4,6,2,6).setRainbow(true).setLifetimeMs(5000).setColor(0x8000FFFF);
            }
        });
        WorldRenderEvents.END_MAIN.register(RenderManager::RenderAll);
    }
}