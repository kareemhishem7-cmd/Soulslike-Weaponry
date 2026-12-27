package net.soulsweaponry.networking.C2S.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

public record KeybindAbilityC2S() implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "keybind_ability");
    public static final CustomPacketPayload.Type<KeybindAbilityC2S> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, KeybindAbilityC2S> CODEC =
            StreamCodec.ofMember(
                    (pkt, buf) -> { },
                    buf -> new KeybindAbilityC2S()
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}