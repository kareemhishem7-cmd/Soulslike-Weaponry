package net.soulsweaponry.items.abilities.userdamaged;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;

public record Aftershock(
        float percentHealthThreshold, float bonusThresholdPerLvl,
        float knockback, float knockbackPerLvl, float damage, float bonusDamagePerLvl, float bonusEnchantDamageMod,
        float expansion, int minCooldown, int cooldown, int reducedCooldownPerLvl, List<MobEffectInstance> targetHitEffects
) implements IAbility {

    @Override
    public boolean onUserDamaged(DamageSource source, float amount, ItemStack stack, LivingEntity user) {
        Level world = user.level();
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        if (user.getHealth() <= user.getMaxHealth() * this.getThreshold(lvl) && !world.isClientSide() && user instanceof Player player && !this.isCoolingDown(player, stack)) {
            float knocback = this.knockback + this.knockbackPerLvl * lvl;
            float damage = this.damage + this.bonusDamagePerLvl * lvl;
            ParticleHandler.singleParticle(world, ParticleTypes.EXPLOSION_EMITTER, player.getX(), player.getY(0.5D), player.getZ(), 0, 0, 0);
            for (Entity entity : world.getEntities(player, player.getBoundingBox().inflate(this.expansion))) {
                if (entity instanceof LivingEntity target && !target.isAlliedTo(player)) {
                    this.damageTarget(target, stack, player, knocback, damage);
                }
            }
            world.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1f, 1f);
            if (!player.isCreative()) {
                this.applyItemCooldown(stack, player, Math.max(this.minCooldown, this.cooldown - lvl * this.reducedCooldownPerLvl));
            }
        }
        return true;
    }

    public void damageTarget(LivingEntity target, ItemStack stack, Player player, float knocback, float damage) {
        if (player.level() instanceof ServerLevel serverWorld) {
            damage += EnchantmentHelper.modifyDamage(serverWorld, stack, target, serverWorld.damageSources().mobAttack(player), 0) * this.bonusEnchantDamageMod;
        }
        for (MobEffectInstance instance : this.targetHitEffects) {
            target.addEffect(new MobEffectInstance(instance));
        }
        target.hurt(player.damageSources().mobAttack(player), damage);
        double x = player.getX() - target.getX();
        double z = player.getZ() - target.getZ();
        target.knockback(knocback, x, z);
    }

    public float getThreshold(int lvl) {
        return this.percentHealthThreshold + this.bonusThresholdPerLvl * lvl;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        List<Component> tooltip = new ArrayList<>();
        MutableComponent health = Component.nullToEmpty(String.format("%.0f", this.getThreshold(WeaponUtil.getUpgradeLevel(stack)) * 100) + "%").copy();
        tooltip.add(Component.translatable("tooltip.soulsweapons.aftershock").withStyle(ChatFormatting.DARK_GREEN));
        tooltip.add(Component.translatable("tooltip.soulsweapons.aftershock.1", health.withStyle(ChatFormatting.RED)).withStyle(ChatFormatting.GRAY));
        if (!this.targetHitEffects.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.soulsweapons.aftershock.2", this.getLocalizedEffectInstanceNames(this.targetHitEffects)).withStyle(ChatFormatting.GRAY));
        }
        return tooltip;
    }
}
