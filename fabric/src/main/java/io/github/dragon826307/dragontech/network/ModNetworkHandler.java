package io.github.dragon826307.dragontech.network;

import io.github.dragon826307.dragontech.DragonTech;
import io.github.dragon826307.dragontech.api.initialize.AutoInitialize;
import io.github.dragon826307.dragontech.api.initialize.InitializePhase;
import io.github.dragon826307.dragontech.api.initialize.Location;
import io.github.dragon826307.dragontech.util.PlayerRecorder;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;

public class ModNetworkHandler {
    @Deprecated
    public static final Identifier DEBUG_ID = Identifier.of(DragonTech.MOD_ID, "debug");
    public static final Identifier HELLO_ID = Identifier.of(DragonTech.MOD_ID, "hello");

    @AutoInitialize(phase = InitializePhase.ON_MOD_INIT_MAIN, priority = @Location(priority = 999))
    private static void init() {
        DragonTech.LOGGER.info("Initializing ModNetworkHandler...");
        PayloadTypeRegistry.playS2C().register(Mod$HelloDragonTechS2CPacket.ID,Mod$HelloDragonTechS2CPacket.CODEC);
        PayloadTypeRegistry.playC2S().register(Mod$HelloDragonTechC2SPacket.ID,Mod$HelloDragonTechC2SPacket.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Mod$HelloDragonTechC2SPacket.ID,((mod$HelloDragonTechC2SPacket, context) -> {
            PlayerRecorder.addPlayer(context.player().getUuid());
            context.server().getPlayerManager().sendCommandTree(context.player());
            DragonTech.LOGGER.info("Send Command Tree Update Packet to {}", context.player().getStringifiedName());
        }));
        ServerPlayConnectionEvents.JOIN.register((serverPlayNetworkHandler, packetSender, minecraftServer) -> packetSender.sendPacket(new Mod$HelloDragonTechS2CPacket()));
        ServerPlayConnectionEvents.DISCONNECT.register((serverPlayNetworkHandler, minecraftServer) -> PlayerRecorder.removePlayer(serverPlayNetworkHandler.getPlayer().getUuid()));
    }
}
