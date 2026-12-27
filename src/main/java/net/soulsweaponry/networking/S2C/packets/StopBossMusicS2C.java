package net.soulsweaponry.networking.S2C.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

public record StopBossMusicS2C(ResourceLocation soundId) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "stop_boss_music");
    public static final CustomPacketPayload.Type<StopBossMusicS2C> TYPE = new CustomPacketPayload.Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, StopBossMusicS2C> CODEC =
            StreamCodec.ofMember(
                    (pkt, buf) -> buf.writeResourceLocation(pkt.soundId()),
                    buf -> new StopBossMusicS2C(buf.readResourceLocation())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
