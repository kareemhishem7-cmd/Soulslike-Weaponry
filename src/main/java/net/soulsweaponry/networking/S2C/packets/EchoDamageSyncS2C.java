package net.soulsweaponry.networking.S2C.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

public record EchoDamageSyncS2C(float echoDamage, float savedDamageMod) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "echo_damage_sync");
    public static final Type<EchoDamageSyncS2C> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, EchoDamageSyncS2C> CODEC =
            StreamCodec.composite(ByteBufCodecs.FLOAT, EchoDamageSyncS2C::echoDamage,
                    ByteBufCodecs.FLOAT, EchoDamageSyncS2C::savedDamageMod,
                    EchoDamageSyncS2C::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}