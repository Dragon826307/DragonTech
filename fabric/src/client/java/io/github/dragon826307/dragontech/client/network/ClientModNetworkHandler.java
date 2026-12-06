package io.github.dragon826307.dragontech.client.network;

import io.github.dragon826307.dragontech.DragonTech;
import io.github.dragon826307.dragontech.api.initialize.AutoInitialize;
import io.github.dragon826307.dragontech.api.initialize.InitializePhase;
import io.github.dragon826307.dragontech.client.DragonTechClient;
import io.github.dragon826307.dragontech.network.Mod$HelloDragonTechC2SPacket;
import io.github.dragon826307.dragontech.network.Mod$HelloDragonTechS2CPacket;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class ClientModNetworkHandler {

    @AutoInitialize(phase = InitializePhase.ON_MOD_INIT_CLIENT)
    private static void init() {
        DragonTech.LOGGER.info("Initializing Client-Side ModNetworkHandler...");
        ClientPlayNetworking.registerGlobalReceiver(Mod$HelloDragonTechS2CPacket.ID,(mod$HelloDragonTechS2CPacket, context) -> {
            DragonTechClient.serverHadDragonTech = true;
            context.responseSender().sendPacket(new Mod$HelloDragonTechC2SPacket());
        });
        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((minecraftClient, clientWorld) -> DragonTechClient.serverHadDragonTech = false);
    }
}
