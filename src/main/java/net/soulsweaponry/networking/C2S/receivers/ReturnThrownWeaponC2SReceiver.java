package net.soulsweaponry.networking.C2S.receivers;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entity.projectile.ReturningProjectile;
import net.soulsweaponry.entitydata.ReturningProjectileData;
import net.soulsweaponry.networking.C2S.packets.ReturnThrownWeaponC2S;

import java.util.UUID;

public class ReturnThrownWeaponC2SReceiver {

    public static void receive(ReturnThrownWeaponC2S pkt, ServerPlayNetworking.Context ctx) {
        MinecraftServer server = ctx.server();
        if (server == null) {
            return;
        }
        ServerPlayer player = ctx.player();
        ServerLevel serverWorld = player.serverLevel();
        server.execute(() -> {
            UUID uuid = ReturningProjectileData.getReturningProjectileUuid(player);
            Component text = Component.translatable("soulsweapons.weapon.no_soulbound_weapon");
            if (uuid != null) {
                Entity entity = serverWorld.getEntity(uuid);
                if (entity instanceof ReturningProjectile projectile) {
                    if (!projectile.shouldReturn()) {
                        serverWorld.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 1f, 1f);
                    }
                    projectile.setShouldReturn(true);
                } else if (ConfigConstructor.inform_player_about_no_soulbound_thrown_weapon) {
                    player.displayClientMessage(text, true);
                }
            } else if (ConfigConstructor.inform_player_about_no_soulbound_thrown_weapon) {
                player.displayClientMessage(text, true);
            }
        });
    }
}
