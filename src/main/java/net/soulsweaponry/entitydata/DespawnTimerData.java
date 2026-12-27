package net.soulsweaponry.entitydata;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class DespawnTimerData {

    public static final String DESPAWN_ID = "despawn_timer";

    public static int addDespawnTicks(IEntityDataSaver entity, int amount) {
        if (entity instanceof Player) {
            return 0;
        }
        CompoundTag nbt = entity.getPersistentData();
        if (!nbt.contains(DESPAWN_ID)) {
            nbt.putInt(DESPAWN_ID, 0);
        }
        int ticks = nbt.getInt(DESPAWN_ID);
        if (ticks < 0) {
            ticks = 0;
        } else {
            ticks += amount;
        }
        nbt.putInt(DESPAWN_ID, ticks);
        return ticks;
    }

    public static int getDespawnTicks(Entity entity) {
        if (entity instanceof Player) {
            return 0;
        }
        IEntityDataSaver target = (IEntityDataSaver)entity;
        if (!target.getPersistentData().contains(DESPAWN_ID)) {
            target.getPersistentData().putInt(DESPAWN_ID, 0);
        }
        return target.getPersistentData().getInt(DESPAWN_ID);
    }

    public static int setDespawnTicks(IEntityDataSaver entity, int amount) {
        if (entity instanceof Player) {
            return 0;
        }
        CompoundTag nbt = entity.getPersistentData();
        nbt.putInt(DESPAWN_ID, amount);
        return amount;
    }
}
