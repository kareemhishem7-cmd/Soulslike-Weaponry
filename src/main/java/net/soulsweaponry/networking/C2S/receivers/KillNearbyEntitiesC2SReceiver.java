package net.soulsweaponry.networking.C2S.receivers;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.soulsweaponry.networking.C2S.packets.KillNearbyEntitiesC2S;

public class KillNearbyEntitiesC2SReceiver {

    public static void receive(KillNearbyEntitiesC2S pkt, ServerPlayNetworking.Context ctx) {
        MinecraftServer server = ctx.server();
        if (server == null) {
            return;
        }
        ServerPlayer player = ctx.player();
        ServerLevel serverWorld = player.serverLevel();
        server.execute(() -> {
            for (Entity entity : serverWorld.getEntities(player, player.getBoundingBox().inflate(100D))) {
                entity.kill();
            }
        });
    }
}
