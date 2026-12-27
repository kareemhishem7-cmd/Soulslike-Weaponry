package net.soulsweaponry.networking.S2C.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import org.joml.Vector3f;

public record ChainLightningS2C(Vector3f from, Vector3f to) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "chain_lightning");
    public static final CustomPacketPayload.Type<ChainLightningS2C> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ChainLightningS2C> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VECTOR3F.cast(),
                    ChainLightningS2C::from,
                    ByteBufCodecs.VECTOR3F.cast(),
                    ChainLightningS2C::to,
                    ChainLightningS2C::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
