package net.soulsweaponry.entitydata;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.soulsweaponry.networking.S2C.packets.EchoDamageSyncS2C;

public class EchoDamageData {

    public static final String ECHO_DAMAGE_ID = "echo_damage";
    public static final String ECHO_DAMAGE_SAVED_MOD_ID = "echo_damage_saved_mod";

    public static void addEchoDamage(LivingEntity entity, float amount) {
        CompoundTag nbt = ((IEntityDataSaver)entity).getPersistentData();
        if (!nbt.contains(ECHO_DAMAGE_ID)) {
            nbt.putFloat(ECHO_DAMAGE_ID, 0);
        }
        float value = nbt.getFloat(ECHO_DAMAGE_ID);
        float savedDamageMod = getEchoDamageSavedMod(entity);
        if (savedDamageMod <= 0f) {
            savedDamageMod = 0.5f;
        }
        if (value < 0) {
            value = 0;
        } else {
            value += amount * savedDamageMod;
        }
        nbt.putFloat(ECHO_DAMAGE_ID, value);
        if (entity instanceof ServerPlayer) {
            syncEchoDamage(value, savedDamageMod, (ServerPlayer) entity);
        }
    }

    public static float getEchoDamage(LivingEntity entity) {
        IEntityDataSaver target = (IEntityDataSaver)entity;
        if (!target.getPersistentData().contains(ECHO_DAMAGE_ID)) {
            target.getPersistentData().putFloat(ECHO_DAMAGE_ID, 0);
        }
        return target.getPersistentData().getFloat(ECHO_DAMAGE_ID);
    }

    public static void setEchoDamage(LivingEntity entity, float amount) {
        CompoundTag nbt = ((IEntityDataSaver)entity).getPersistentData();
        nbt.putFloat(ECHO_DAMAGE_ID, amount);
        if (entity instanceof ServerPlayer) {
            syncEchoDamage(amount, getEchoDamageSavedMod(entity), (ServerPlayer) entity);
        }
    }

    /**
     * Storing damage multiplies the value by this value before saving.
     */
    public static float getEchoDamageSavedMod(LivingEntity entity) {
        IEntityDataSaver target = (IEntityDataSaver)entity;
        if (!target.getPersistentData().contains(ECHO_DAMAGE_SAVED_MOD_ID)) {
            target.getPersistentData().putFloat(ECHO_DAMAGE_SAVED_MOD_ID, 0);
        }
        return target.getPersistentData().getFloat(ECHO_DAMAGE_SAVED_MOD_ID);
    }

    /**
     * Storing damage multiplies the value by this value before saving.
     */
    public static void setEchoDamageSavedMod(LivingEntity entity, float amount) {
        CompoundTag nbt = ((IEntityDataSaver)entity).getPersistentData();
        nbt.putFloat(ECHO_DAMAGE_SAVED_MOD_ID, amount);
    }

    public static void syncEchoDamage(float damage, float savedDamageMod, ServerPlayer entity) {
        ServerPlayNetworking.send(entity, new EchoDamageSyncS2C(damage, savedDamageMod));
    }
}
