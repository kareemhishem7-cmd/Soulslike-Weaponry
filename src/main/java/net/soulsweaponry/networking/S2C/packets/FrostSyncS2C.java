package net.soulsweaponry.networking.S2C.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

public record FrostSyncS2C(int frostValue, boolean isFrostCoolingDown) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "frost_data_sync");
    public static final Type<FrostSyncS2C> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, FrostSyncS2C> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, FrostSyncS2C::frostValue,
                    ByteBufCodecs.BOOL, FrostSyncS2C::isFrostCoolingDown,
                    FrostSyncS2C::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}