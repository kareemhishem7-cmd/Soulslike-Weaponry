package net.soulsweaponry.networking.C2S.receivers;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.soulsweaponry.networking.C2S.packets.DamagingBoxC2S;

import java.util.UUID;

public class DamagingBoxC2SReceiver {

    public static void receive(DamagingBoxC2S pkt, ServerPlayNetworking.Context ctx) {
        MinecraftServer server = ctx.server();
        if (server == null) {
            return;
        }
        ServerPlayer player = ctx.player();
        ServerLevel serverWorld = player.serverLevel();
        BlockPos blockPos = pkt.blockPos();
        double expansion = pkt.expansion();
        float damage = pkt.damage();
        float knockbackStrength = pkt.knockbackStrength();
        float knockbackX = pkt.knockbackX();
        float knockbackZ = pkt.knockbackZ();
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(pkt.soundId());
        BlockPos soundPos = pkt.soundPos();
        UUID attackerUUID = pkt.attackerUuid();
        server.execute(() -> {
            Entity attacker = serverWorld.getEntity(attackerUUID);
            DamageSource source;
            if (attacker instanceof LivingEntity living) {
                source = serverWorld.damageSources().mobAttack(living);
            } else {
                source = serverWorld.damageSources().generic();
            }
            for (Entity entity : serverWorld.getEntities(player, new AABB(blockPos).inflate(expansion))) {
                if (entity instanceof LivingEntity target) {
                    target.hurt(source, damage);
                    if (knockbackX == 0 && knockbackZ == 0) {
                        double x = blockPos.getX() - target.getX();
                        double z = blockPos.getZ() - target.getZ();
                        target.knockback(knockbackStrength, x, z);
                    } else {
                        target.knockback(knockbackStrength, knockbackX, knockbackZ);
                    }
                }
            }
            serverWorld.playSound(null, soundPos, sound, SoundSource.HOSTILE, 1f, 1f);
        });
    }
}
