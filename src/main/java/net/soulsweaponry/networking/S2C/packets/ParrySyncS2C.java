package net.soulsweaponry.networking.S2C.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

public record ParrySyncS2C(int parryTick, int parryFrames, int maxTicks) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "parry_data_sync");
    public static final CustomPacketPayload.Type<ParrySyncS2C> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ParrySyncS2C> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT.cast(), ParrySyncS2C::parryTick,
                    ByteBufCodecs.INT.cast(), ParrySyncS2C::parryFrames,
                    ByteBufCodecs.INT.cast(), ParrySyncS2C::maxTicks,
                    ParrySyncS2C::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}