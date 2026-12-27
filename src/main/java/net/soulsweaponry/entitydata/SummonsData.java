package net.soulsweaponry.entitydata;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.soulsweaponry.networking.S2C.packets.SummonUUIDsSyncS2C;
import net.soulsweaponry.util.NbtHelper;

import java.util.UUID;

public class SummonsData {

    public static UUID[] addSummonUUID(IEntityDataSaver entity, UUID uuid, String listId) {
        CompoundTag nbt = entity.getPersistentData();
        NbtHelper.addUUIDToArr(nbt, uuid, listId);
        if (entity instanceof ServerPlayer player) {
            syncUUIDArr(NbtHelper.getUUIDArr(nbt, listId), listId, player);
        }
        return NbtHelper.getUUIDArr(nbt, listId);
    }

    public static UUID[] getAliveSummons(LivingEntity entity, String listId) {
        return NbtHelper.getUUIDArr(((IEntityDataSaver)entity).getPersistentData(), listId);
    }

    public static UUID[] removeSummonUUID(IEntityDataSaver entity, UUID uuid, String listId) {
        CompoundTag nbt = entity.getPersistentData();
        NbtHelper.removeUUIDFromArr(nbt, uuid, listId);
        if (entity instanceof ServerPlayer player) {
            syncUUIDArr(NbtHelper.getUUIDArr(nbt, listId), listId, player);
        }
        return NbtHelper.getUUIDArr(nbt, listId);
    }

    public static void syncUUIDArr(UUID[] uuids, String listId, ServerPlayer player) {
        ServerPlayNetworking.send(player, new SummonUUIDsSyncS2C(listId, uuids));
    }
}