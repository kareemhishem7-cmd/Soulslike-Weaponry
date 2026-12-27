package net.soulsweaponry.networking.S2C.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

import java.util.UUID;

public record SummonUUIDsSyncS2C(String listId, UUID[] uuids) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "summons_uuids_sync");
    public static final CustomPacketPayload.Type<SummonUUIDsSyncS2C> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, SummonUUIDsSyncS2C> CODEC =
            StreamCodec.ofMember(
                    (pkt, buf) -> {
                        buf.writeInt(pkt.uuids().length);
                        buf.writeUtf(pkt.listId());
                        for (UUID uuid : pkt.uuids()) {
                            buf.writeUUID(uuid);
                        }
                    },
                    buf -> {
                        int len = buf.readInt();
                        String listId = buf.readUtf();
                        UUID[] arr = new UUID[len];
                        for (int i = 0; i < len; i++) {
                            arr[i] = buf.readUUID();
                        }
                        return new SummonUUIDsSyncS2C(listId, arr);
                    }
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}