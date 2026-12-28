package net.soulsweaponry.items.abilities.usagetick;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.entitydata.BleedData;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record Sawblade(
        float range, float boxExpansion, float damage, float bonusDamagePerLvl, float bonusEnchantDamageMod, float knockback,
        int bleed, float bleedPerLvl, int bleedDuration, int bleedDurationPerLvl,
        int bleedAmp, float bleedAmpPerLvl, int maxUseTime, int bonusMaxUseTimePerLvl,
        int minCooldown, int cooldown, int reducedCooldownPerLvl

) implements IChargeUsageTicks {

    @Override
    public void usageTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (remainingUseTicks > 0) {
            Vec3 vecBlocksAway = user.getLookAngle().scale(this.range).add((user).position());
            AABB chunkBox = new AABB(user.getX(), user.getY(), user.getZ(), vecBlocksAway.x, vecBlocksAway.y + 1, vecBlocksAway.z).inflate(this.boxExpansion);
            List<Entity> nearbyEntities = world.getEntities(user, chunkBox);
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            float damage = this.damage + bonusDamagePerLvl * lvl;
            int duration = this.bleedDuration + this.bleedDurationPerLvl * lvl;
            int amp = (int) (this.bleedAmp + this.bleedAmpPerLvl * lvl);
            for (Entity nearbyEntity : nearbyEntities) {
                if (nearbyEntity instanceof LivingEntity target && world instanceof ServerLevel serverWorld) {
                    if (target.hurt(world.damageSources().mobAttack(user), damage
                            + EnchantmentHelper.modifyDamage(serverWorld, stack, target, world.damageSources().mobAttack(user), 0) * this.bonusEnchantDamageMod)) {
                        world.playSound(null, user.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1f, 1f);
                        target.knockback(this.knockback, 0, 0);
                        BleedData.addBleed(target, (int) (this.bleed + this.bleedPerLvl * lvl));
                        target.addEffect(new MobEffectInstance(EffectRegistry.BLEED, duration, amp));
                    }
                }
            }
            world.addParticle(ParticleTypes.SWEEP_ATTACK, vecBlocksAway.x(), vecBlocksAway.y() + 1F, vecBlocksAway.z(), user.getRandom().nextInt(10) - 5, user.getRandom().nextInt(10) - 5, user.getRandom().nextInt(10) - 5);
        } else {
            user.releaseUsingItem();
        }
    }

    @Override
    public int getCooldown(ItemStack stack, int ticksUsed) {
        return Math.max(this.minCooldown, this.cooldown - WeaponUtil.getUpgradeLevel(stack) * this.reducedCooldownPerLvl - ticksUsed);
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return this.maxUseTime + WeaponUtil.getUpgradeLevel(stack) * this.bonusMaxUseTimePerLvl;
    }

    @Override
    public ItemUseAnimation getUseAction() {
        return ItemUseAnimation.BOW;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.sawblade").withStyle(ChatFormatting.DARK_RED),
                Component.translatable("tooltip.soulsweapons.sawblade.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.sawblade.2").withStyle(ChatFormatting.GRAY)
        );
    }
}
