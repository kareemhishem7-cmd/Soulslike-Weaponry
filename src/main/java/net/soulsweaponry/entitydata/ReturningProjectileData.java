package net.soulsweaponry.entitydata;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.soulsweaponry.networking.S2C.packets.ReturningProjectileDataSyncS2C;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ReturningProjectileData {

    public static final String PROJECTILE_ID = "returning_projectile_uuid";

    @Nullable
    public static UUID getReturningProjectileUuid(LivingEntity entity) {
        CompoundTag nbt = ((IEntityDataSaver)entity).getPersistentData();
        if (!nbt.contains(PROJECTILE_ID)) {
            return null;
        }
        return nbt.getUUID(PROJECTILE_ID);
    }

    public static UUID setReturningProjectileUuid(LivingEntity entity, UUID uuid) {
        CompoundTag nbt = ((IEntityDataSaver)entity).getPersistentData();
        nbt.putUUID(PROJECTILE_ID, uuid);
        if (entity instanceof ServerPlayer) {
            syncData(uuid, (ServerPlayer) entity);
        }
        return uuid;
    }

    public static void syncData(UUID uuid, ServerPlayer entity) {
        ServerPlayNetworking.send(entity, new ReturningProjectileDataSyncS2C(uuid));
    }
}