package net.soulsweaponry.networking.S2C.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

import java.util.UUID;

public record ReturningProjectileDataSyncS2C(UUID projectileUuid) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "returning_projectile_uuid_sync");
    public static final Type<ReturningProjectileDataSyncS2C> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ReturningProjectileDataSyncS2C> CODEC =
            StreamCodec.ofMember(
                    (pkt, buf) -> buf.writeUUID(pkt.projectileUuid()),
                    buf -> new ReturningProjectileDataSyncS2C(buf.readUUID())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}