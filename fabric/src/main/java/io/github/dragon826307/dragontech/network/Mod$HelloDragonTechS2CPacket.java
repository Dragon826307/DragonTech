package io.github.dragon826307.dragontech.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record Mod$HelloDragonTechS2CPacket() implements CustomPayload {
    public static final CustomPayload.Id<Mod$HelloDragonTechS2CPacket> ID = new CustomPayload.Id<>(ModNetworkHandler.HELLO_ID);
    public static final PacketCodec<PacketByteBuf,Mod$HelloDragonTechS2CPacket> CODEC = PacketCodec.unit(new Mod$HelloDragonTechS2CPacket());
    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
