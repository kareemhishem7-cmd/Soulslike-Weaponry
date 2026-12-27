package net.soulsweaponry.networking.S2C.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

public record FlashParticleS2C(double x, double y, double z, int color, float sizeMod) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "flash_particle");
    public static final CustomPacketPayload.Type<FlashParticleS2C> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, FlashParticleS2C> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE.cast(), FlashParticleS2C::x,
                    ByteBufCodecs.DOUBLE.cast(), FlashParticleS2C::y,
                    ByteBufCodecs.DOUBLE.cast(), FlashParticleS2C::z,
                    ByteBufCodecs.INT.cast(), FlashParticleS2C::color,
                    ByteBufCodecs.FLOAT.cast(),   FlashParticleS2C::sizeMod,
                    FlashParticleS2C::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}