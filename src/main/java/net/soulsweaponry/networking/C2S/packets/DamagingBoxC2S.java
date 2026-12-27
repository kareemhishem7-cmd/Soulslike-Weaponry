package net.soulsweaponry.networking.C2S.packets;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

import java.util.UUID;

public record DamagingBoxC2S(
        BlockPos blockPos,
        double expansion,
        float damage,
        float knockbackStrength,
        float knockbackX,
        float knockbackZ,
        ResourceLocation soundId,
        BlockPos soundPos,
        UUID attackerUuid
) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "damaging_box");
    public static final CustomPacketPayload.Type<DamagingBoxC2S> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, DamagingBoxC2S> CODEC = StreamCodec.ofMember(
                    (pkt, buf) -> {
                        buf.writeBlockPos(pkt.blockPos());
                        buf.writeDouble(pkt.expansion());
                        buf.writeFloat(pkt.damage());
                        buf.writeFloat(pkt.knockbackStrength());
                        buf.writeFloat(pkt.knockbackX());
                        buf.writeFloat(pkt.knockbackZ());
                        buf.writeResourceLocation(pkt.soundId());
                        buf.writeBlockPos(pkt.soundPos());
                        buf.writeUUID(pkt.attackerUuid());
                    },
                    buf -> new DamagingBoxC2S(
                            buf.readBlockPos(),
                            buf.readDouble(),
                            buf.readFloat(),
                            buf.readFloat(),
                            buf.readFloat(),
                            buf.readFloat(),
                            buf.readResourceLocation(),
                            buf.readBlockPos(),
                            buf.readUUID()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
