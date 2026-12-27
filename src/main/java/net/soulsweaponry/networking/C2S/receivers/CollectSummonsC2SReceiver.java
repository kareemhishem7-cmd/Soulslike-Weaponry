package net.soulsweaponry.networking.C2S.receivers;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entity.mobs.Remnant;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.items.abilities.targetdeath.SoulHarvest;
import net.soulsweaponry.networking.C2S.packets.CollectSummonsC2S;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;

import java.util.Optional;

public class CollectSummonsC2SReceiver {

    public static void receive(CollectSummonsC2S pkt, ServerPlayNetworking.Context ctx) {
        MinecraftServer server = ctx.server();
        if (server == null) {
            return;
        }
        ServerPlayer player = ctx.player();
        ServerLevel serverWorld = player.serverLevel();
        server.execute(() -> {
            for (InteractionHand hand : InteractionHand.values()) {
                Item handItem = player.getItemInHand(hand).getItem();
                if (handItem instanceof IHasAbilities hasAbilities) {
                    Optional<SoulHarvest> ability = hasAbilities.findAbility(SoulHarvest.class);
                    if (ability.isPresent() && ability.get().canCollectSouls()) {
                        int collectedSouls = 0;
                        for (Entity entity : serverWorld.getEntities(player, player.getBoundingBox().inflate(8))) {
                            if (entity instanceof Remnant remnant && remnant.getOwner() != null && remnant.getOwner().equals(player)) {
                                collectedSouls += remnant.getSoulAmount();
                                ParticleHandler.particleSphereList(serverWorld, 10, entity.getX(), entity.getY(), entity.getZ(), ParticleEvents.DARK_EXPLOSION_LIST, 0.3f);
                                serverWorld.playSound(null, entity.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.PLAYERS, 0.5f, 0.7f);
                                entity.discard();
                            }
                        }
                        Component msg = null;
                        if (ConfigConstructor.inform_player_about_no_souls_to_collect && collectedSouls == 0) {
                            msg = Component.translatableWithFallback("soulsweapons.weapon.no_collected_souls", "There were no bound allies to collect!");
                        } else if (ConfigConstructor.inform_player_about_collected_souls && collectedSouls > 0) {
                            msg = Component.translatable("soulsweapons.weapon.collected_souls", collectedSouls).append(handItem.getDescription());
                        }
                        ability.get().addAmount(player.getItemInHand(hand), collectedSouls);
                        if (msg != null) {
                            player.displayClientMessage(msg, true);
                        }
                    }
                }
            }
        });
    }
}
