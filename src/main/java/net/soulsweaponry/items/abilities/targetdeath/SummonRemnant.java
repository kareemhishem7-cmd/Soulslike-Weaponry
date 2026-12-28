package net.soulsweaponry.items.abilities.targetdeath;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.entity.mobs.Remnant;
import net.soulsweaponry.items.abilities.ISummonAlliesAbility;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.SoundRegistry;

import java.util.List;
import java.util.Random;

public record SummonRemnant(boolean allowNonUndeadChance, double summonChance, int maxSummons, String summonListId) implements ISummonAlliesAbility {

    @Override
    public void onTargetDeath(DamageSource damageSource, ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (target.isInvertedHealAndHarm() || this.allowNonUndeadChance) {
            double chance = new Random().nextDouble();
            Level world = attacker.getCommandSenderWorld();
            if (!world.isClientSide() && this.canSummonEntity((ServerLevel) world, attacker, this.getSummonsListId()) && chance < this.summonChance) {
                Remnant entity = new Remnant(EntityRegistry.REMNANT, world);
                entity.setPosRaw(target.getX(), target.getY() + .1F, target.getZ());
                entity.tame((Player) attacker);
                world.addFreshEntity(entity);
                this.saveSummonUuid(attacker, entity.getUUID());
                world.playSound(null, target.blockPosition(), SoundRegistry.NIGHTFALL_SPAWN_EVENT, SoundSource.PLAYERS, 1f, 1f);
                if (!attacker.level().isClientSide()) {
                    ParticleHandler.particleOutburstMap(attacker.level(), 50, target.getX(), target.getY(), target.getZ(), ParticleEvents.SOUL_RUPTURE_MAP, 1f);
                }
            }
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.ghost_summoner").withStyle(ChatFormatting.DARK_AQUA),
                Component.translatable("tooltip.soulsweapons.ghost_summoner.description.1").withStyle(ChatFormatting.GRAY)
        );
    }

    @Override
    public int getMaxSummons() {
        return this.maxSummons;
    }

    @Override
    public String getSummonsListId() {
        return this.summonListId;
    }
}
