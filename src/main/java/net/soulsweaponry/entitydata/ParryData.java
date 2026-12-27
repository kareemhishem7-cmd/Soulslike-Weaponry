package net.soulsweaponry.entitydata;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.soulsweaponry.networking.S2C.packets.ParrySyncS2C;

public class ParryData {

    public static final String PARRY_TICKS_ID = "parry_ticks";
    public static final String MAX_PARRY_TICKS_ID = "max_parry_ticks";
    public static final String PARRY_FRAMES_ID = "parry_frames";

    public static void addParryTicks(Player player, int ticks) {
        IEntityDataSaver saver = (IEntityDataSaver) player;
        CompoundTag nbt = saver.getPersistentData();
        int maxTicks = getMaxParryTicks(player);
        if (!nbt.contains(PARRY_TICKS_ID)) {
            nbt.putInt(PARRY_TICKS_ID, 0);
        }
        int tick = nbt.getInt(PARRY_TICKS_ID);
        if (tick >= maxTicks) {
            tick = 0;
        } else {
            tick += ticks;
        }
        nbt.putInt(PARRY_TICKS_ID, tick);
        syncTicks(tick, getParryFrames(player), maxTicks, (ServerPlayer) player);
    }

    public static void setParryTicks(IEntityDataSaver player, int ticks, int frames, int maxTicks) {
        CompoundTag nbt = player.getPersistentData();
        nbt.putInt(PARRY_TICKS_ID, ticks);
        nbt.putInt(PARRY_FRAMES_ID, frames);
        nbt.putInt(MAX_PARRY_TICKS_ID, maxTicks);
        syncTicks(ticks, frames, maxTicks, (ServerPlayer) player);
    }

    public static int getParryTicks(Player player) {
        IEntityDataSaver entity = (IEntityDataSaver)player;
        if (!entity.getPersistentData().contains(PARRY_TICKS_ID)) {
            entity.getPersistentData().putInt(PARRY_TICKS_ID, 0);
        }
        return entity.getPersistentData().getInt(PARRY_TICKS_ID);
    }

    public static boolean successfulParry(Player player, boolean checkIfCanBeParried, DamageSource source) {
        int ticks = ParryData.getParryTicks(player);
        int frames = ParryData.getParryFrames(player);
        boolean bl = true;
        if (checkIfCanBeParried) {
            bl = !source.is(DamageTypeTags.BYPASSES_SHIELD);
        }
        return ticks >= 1 && ticks <= frames && bl;
    }

    /**
     * Actual frames the player can counter opponents.
     */
    public static int getParryFrames(Player player) {
        IEntityDataSaver entity = (IEntityDataSaver)player;
        if (!entity.getPersistentData().contains(PARRY_FRAMES_ID)) {
            entity.getPersistentData().putInt(PARRY_FRAMES_ID, 0);
        }
        return entity.getPersistentData().getInt(PARRY_FRAMES_ID);
    }

    /**
     * How long the parry animation will last.
     */
    public static int getMaxParryTicks(Player player) {
        IEntityDataSaver entity = (IEntityDataSaver)player;
        if (!entity.getPersistentData().contains(MAX_PARRY_TICKS_ID)) {
            entity.getPersistentData().putInt(MAX_PARRY_TICKS_ID, 0);
        }
        return entity.getPersistentData().getInt(MAX_PARRY_TICKS_ID);
    }

    public static void syncTicks(int ticks, int frames, int maxTicks, ServerPlayer player) {
        ServerPlayNetworking.send(player, new ParrySyncS2C(ticks, frames, maxTicks));
    }
}
