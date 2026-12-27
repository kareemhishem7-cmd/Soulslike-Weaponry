package net.soulsweaponry.networking.C2S.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

public record ReturnThrownWeaponC2S() implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "try_return_thrown_weapons");
    public static final CustomPacketPayload.Type<ReturnThrownWeaponC2S> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ReturnThrownWeaponC2S> CODEC =
            StreamCodec.ofMember(
                    (pkt, buf) -> { },
                    buf -> new ReturnThrownWeaponC2S()
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}