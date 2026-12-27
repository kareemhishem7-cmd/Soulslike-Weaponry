package net.soulsweaponry.networking.C2S.receivers;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entity.mobs.FreyrSwordEntity;
import net.soulsweaponry.entitydata.FreyrSwordSummonData;
import net.soulsweaponry.networking.C2S.packets.ReturnFreyrSwordC2S;

import java.util.UUID;

public class ReturnFreyrSwordC2SReceiver {

    public static void receive(ReturnFreyrSwordC2S pkt, ServerPlayNetworking.Context ctx) {
        MinecraftServer server = ctx.server();
        if (server == null) {
            return;
        }
        ServerPlayer player = ctx.player();
        ServerLevel serverWorld = player.serverLevel();
        server.execute(() -> {
            Component text = Component.translatable("soulsweapons.weapon.no_freyr_sword");
            UUID uuid = FreyrSwordSummonData.getSummonUuid(player);
            if (uuid != null && player.blockPosition() != null) {
                Entity sword = serverWorld.getEntity(uuid);
                if (sword instanceof FreyrSwordEntity freyrSword) {
                    if (!freyrSword.insertStack(player)) {
                        freyrSword.setPosRaw(player.getX(), player.getEyeY(), player.getZ());
                        freyrSword.dropStack();
                    }
                    freyrSword.discard();
                } else if (ConfigConstructor.inform_player_about_no_bound_freyr_sword) {
                    player.displayClientMessage(text, true);
                }
            }
        });
    }
}
