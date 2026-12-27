package net.soulsweaponry.networking.S2C.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

public record PostureSyncS2C(int posture) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "posture_data_sync");
    public static final Type<PostureSyncS2C> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, PostureSyncS2C> CODEC =
            StreamCodec.composite(ByteBufCodecs.INT, PostureSyncS2C::posture, PostureSyncS2C::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}