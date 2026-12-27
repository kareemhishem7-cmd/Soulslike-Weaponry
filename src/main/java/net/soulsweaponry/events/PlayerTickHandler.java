package net.soulsweaponry.events;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.soulsweaponry.entitydata.IEntityDataSaver;
import net.soulsweaponry.entitydata.ParryData;
import net.soulsweaponry.entitydata.TargetPostureData;

public class PlayerTickHandler implements ServerTickEvents.StartTick {

    @Override
    public void onStartTick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            int frames = ParryData.getParryTicks(player);
            if (frames >= 1) {
                ParryData.addParryTicks(player, 1);
                player.releaseUsingItem();
            }
            if (player.getLastHurtMob() != null) {
                TargetPostureData.updateTargetPosture((IEntityDataSaver) player, player.getLastHurtMob());
            } else {
                TargetPostureData.resetValues((IEntityDataSaver) player);
            }
        }
    }
}
