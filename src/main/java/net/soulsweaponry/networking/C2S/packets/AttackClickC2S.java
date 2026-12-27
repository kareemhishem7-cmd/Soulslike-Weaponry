package net.soulsweaponry.networking.C2S.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

public record AttackClickC2S() implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "attack_click");
    public static final Type<AttackClickC2S> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, AttackClickC2S> CODEC =
            StreamCodec.ofMember(
                    (pkt, buf) -> { },
                    buf -> new AttackClickC2S()
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}