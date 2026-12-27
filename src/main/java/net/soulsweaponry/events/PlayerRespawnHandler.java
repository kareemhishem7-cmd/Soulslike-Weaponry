package net.soulsweaponry.events;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.soulsweaponry.entitydata.IEntityDataSaver;
import net.soulsweaponry.entitydata.ReturningProjectileData;

import java.util.UUID;

public class PlayerRespawnHandler implements ServerPlayerEvents.CopyFrom {

    @Override
    public void copyFromPlayer(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
        CompoundTag oldData = ((IEntityDataSaver) oldPlayer).getPersistentData();
        CompoundTag newData = ((IEntityDataSaver) newPlayer).getPersistentData();

        if (oldData.contains(ReturningProjectileData.PROJECTILE_ID)) {
            UUID uuid = oldData.getUUID(ReturningProjectileData.PROJECTILE_ID);
            newData.putUUID(ReturningProjectileData.PROJECTILE_ID, uuid);
            ReturningProjectileData.syncData(uuid, newPlayer);
        }
    }
}
