package net.soulsweaponry.items.abilities.userdamaged;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record LifeGuard(
        double reducedDamagePercent, double bonusReducedDmgPercentPerLvl,
        double saveLifeChancePercent, double bonusSaveChancePerLvl,
        float lifeSaveExplosionDamage, float lifeSaveExplosionBonusDmgPerLvl,
        float lifeSaveExplosionKnockback, float lifeSaveExplosionBonusKnockbackPerLvl,
        float lifeSaveExplosionRange, float lifeSaveBonusExplosionRangePerLvl, // 2.5D, ?
        int lifeSaveStackDamage, int lifeSaveReducedStackDmgPerLvl
) implements IAbility {

    @Override
    public float modifyUserDamageTaken(LivingEntity user, float damageTaken, DamageSource source, ItemStack stack, InteractionHand hand) {
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        float damage = Math.max(0, (float) (damageTaken * (1D - this.getReducedDamagePercent(lvl))));
        int rounded = Math.round(damageTaken);
        damageTaken = damage;
        int j = Math.min(rounded, 10);
        for (int i = 0; i < j; i++) {
            ParticleHandler.singleParticle(user.level(), ParticleTypes.SOUL, user.getRandomX(1f), user.getRandomY(), user.getRandomZ(1f), 0, 0, 0);
        }
        user.level().playSound(null, user.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1f, 1f);
        // Chance to save the player
        double savePercent = this.getLifeSaveChance(lvl);
        float explosionRange = this.lifeSaveExplosionRange + this.lifeSaveBonusExplosionRangePerLvl * lvl;
        if (user.getHealth() - damageTaken < 0 && !user.level().isClientSide() && savePercent < user.getRandom().nextDouble()) {
            ParticleHandler.particleSphereList(user.level(), 500, user.getX(), user.getY(), user.getZ(), 0.4f, ParticleTypes.SCULK_SOUL, ParticleTypes.SMOKE);
            user.level().playSound(null, user.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1f, 1f);
            float explosionDamage = this.lifeSaveExplosionDamage + this.lifeSaveExplosionBonusDmgPerLvl * lvl;
            float explosionKnockback = this.lifeSaveExplosionKnockback + this.lifeSaveExplosionBonusKnockbackPerLvl * lvl;
            for (Entity entity1 : user.level().getEntities(user, user.getBoundingBox().inflate(explosionRange))) {
                if (entity1 instanceof LivingEntity living) {
                    living.hurt(user.damageSources().explosion(user, user), explosionDamage);
                    double x = user.getX() - living.getX();
                    double z = user.getZ() - living.getZ();
                    living.knockback(explosionKnockback, x, z);
                }
            }
            damageTaken = 0f;
            rounded += this.lifeSaveStackDamage();
        }
        if (rounded > 0) {
            stack.hurtAndBreak(rounded, user, LivingEntity.getSlotForHand(hand));
        }
        return damageTaken;
    }

    public double getReducedDamagePercent(int itemLvl) {
        return this.reducedDamagePercent + this.bonusReducedDmgPercentPerLvl * itemLvl;
    }

    public double getLifeSaveChance(int itemLvl) {
        return this.saveLifeChancePercent + this.bonusSaveChancePerLvl * itemLvl;
    }

    public int getLifeSaveStackDamage(int itemLvl) {
        return this.lifeSaveStackDamage - this.lifeSaveReducedStackDmgPerLvl * itemLvl;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        return List.of(
                Component.translatable("tooltip.soulsweapons.life_guard").withStyle(ChatFormatting.RED),
                Component.translatable("tooltip.soulsweapons.life_guard.1", String.format("%.1f", this.getReducedDamagePercent(lvl) * 100) + "%").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.life_guard.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.life_guard.3").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.life_guard.4", String.format("%.1f", this.getLifeSaveChance(lvl) * 100) + "%").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.life_guard.5").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.life_guard.6", this.getLifeSaveStackDamage(lvl)).withStyle(ChatFormatting.DARK_GRAY)
        );
    }
}
