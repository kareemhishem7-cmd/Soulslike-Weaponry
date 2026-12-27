package net.soulsweaponry.entitydata;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.soulsweaponry.networking.S2C.packets.FreyrSwordSummonDataSyncS2C;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class FreyrSwordSummonData {

    public static final String SUMMON_ID = "freyr_sword_summon_uuid";

    @Nullable
    public static UUID getSummonUuid(LivingEntity entity) {
        CompoundTag nbt = ((IEntityDataSaver)entity).getPersistentData();
        if (!nbt.contains(SUMMON_ID)) {
            return null;
        }
        return nbt.getUUID(SUMMON_ID);
    }

    public static UUID setSummonUuid(LivingEntity entity, UUID uuid) {
        CompoundTag nbt = ((IEntityDataSaver)entity).getPersistentData();
        nbt.putUUID(SUMMON_ID, uuid);
        if (entity instanceof ServerPlayer) {
            syncData(uuid, (ServerPlayer) entity);
        }
        return uuid;
    }

    public static void syncData(UUID uuid, ServerPlayer entity) {
        ServerPlayNetworking.send(entity, new FreyrSwordSummonDataSyncS2C(uuid));
    }
}