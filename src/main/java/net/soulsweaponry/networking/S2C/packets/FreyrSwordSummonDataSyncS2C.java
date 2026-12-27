package net.soulsweaponry.networking.S2C.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

import java.util.UUID;

public record FreyrSwordSummonDataSyncS2C(UUID freyrSwordUuid) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "freyr_sword_summon_uuid_sync");
    public static final Type<FreyrSwordSummonDataSyncS2C> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, FreyrSwordSummonDataSyncS2C> CODEC =
            StreamCodec.ofMember(
                    (pkt, buf) -> buf.writeUUID(pkt.freyrSwordUuid()),
                    buf -> new FreyrSwordSummonDataSyncS2C(buf.readUUID())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}