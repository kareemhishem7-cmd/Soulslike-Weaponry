package net.soulsweaponry.networking.C2S.receivers;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.soulsweaponry.items.misc.MoonstoneRing;
import net.soulsweaponry.networking.C2S.packets.MoonlightC2S;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.ItemRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.registry.WeaponRegistry;

public class MoonlightC2SReceiver {

    public static void receive(MoonlightC2S pkt, ServerPlayNetworking.Context ctx) {
        MinecraftServer server = ctx.server();
        if (server == null) {
            return;
        }
        ServerPlayer player = ctx.player();
        ServerLevel serverWorld = player.serverLevel();
        server.execute(() -> {
            if (!player.getCooldowns().isOnCooldown(ItemRegistry.MOONSTONE_RING)) {
                boolean hasEffect = player.hasEffect(EffectRegistry.MOON_HERALD);
                int amp = hasEffect ? player.getEffect(EffectRegistry.MOON_HERALD).getAmplifier() + 1 : 0;
                MoonstoneRing.MOONSTONE_RING_SHOOT_MOONLIGHT.shootMoonlight(serverWorld, WeaponRegistry.MOONLIGHT_SHORTSWORD.getDefaultInstance(), player, amp, 0);
                player.getCooldowns().addCooldown(ItemRegistry.MOONSTONE_RING, MoonstoneRing.MOONSTONE_RING_SHOOT_MOONLIGHT.cooldownWithEffect());
                player.swing(InteractionHand.MAIN_HAND, true);
                serverWorld.playSound(null, player.blockPosition(), SoundRegistry.MOONLIGHT_SMALL_EVENT, SoundSource.PLAYERS, 1f, 1f);
            }
        });
    }
}
