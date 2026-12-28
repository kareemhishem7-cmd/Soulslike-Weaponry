package net.soulsweaponry.networking.C2S.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;

public record MoonlightC2S() implements CustomPacketPayload {

    public static final Identifier ID = Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "moonlight");
    public static final CustomPacketPayload.Type<MoonlightC2S> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, MoonlightC2S> CODEC =
            StreamCodec.ofMember(
                    (pkt, buf) -> { },
                    buf -> new MoonlightC2S()
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}