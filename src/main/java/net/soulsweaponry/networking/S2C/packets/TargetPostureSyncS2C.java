package net.soulsweaponry.networking.S2C.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

public record TargetPostureSyncS2C(int posture, String name, int maxPosture) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "target_posture_data_sync");
    public static final Type<TargetPostureSyncS2C> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, TargetPostureSyncS2C> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, TargetPostureSyncS2C::posture,
                    ByteBufCodecs.STRING_UTF8, TargetPostureSyncS2C::name,
                    ByteBufCodecs.INT, TargetPostureSyncS2C::maxPosture,
                    TargetPostureSyncS2C::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}