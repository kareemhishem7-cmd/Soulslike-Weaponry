package net.soulsweaponry.items.abilities.stoppedusing;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;
import java.util.function.Predicate;

public record SonicBoom(
        float targetSearchRange, float bonusTargetSearchRangePerLvl,
        float maxTargetRange, float bonusMaxRangePerLvl,
        float damage, float bonusDamagePerLvl, float bonusEnchantDamageMod,
        float knockbackPowerMod, float bonusKnockbackModPerLvl,
        int minCooldown, int cooldown, int reducedCooldownPerLvl
) implements IChargeToUse {

    @Override
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (!(user instanceof Player player) || this.isCoolingDown(player, stack) || !(world instanceof ServerLevel serverWorld) || ticksUsed < 10) {
            return;
        }

        int lvl = WeaponUtil.getUpgradeLevel(stack);
        float searchRange = this.getSearchRange(lvl);
        float maxRange    = this.getMaxRange(lvl);
        float queryRadius = Math.max(searchRange, maxRange);
        AABB queryBox = user.getBoundingBox().inflate(queryRadius);

        Predicate<LivingEntity> nonTeammate = e -> !e.isAlliedTo(user) && !(e instanceof ArmorStand) && !e.equals(user);
        TargetingConditions targetPredicate = TargetingConditions.forNonCombat()
                .range(searchRange)
                .ignoreLineOfSight()
                .selector(nonTeammate);

        // Prefer current attack target if valid & within maxRange
        LivingEntity target = null;
        LivingEntity current = user.getLastHurtMob();
        if (current != null && nonTeammate.test(current)) {
            double maxRangeSq = maxRange * maxRange;
            if (user.distanceToSqr(current) <= maxRangeSq) {
                target = current;
            }
        }
        if (target == null) {
            target = world.getNearestEntity(LivingEntity.class, targetPredicate, user,
                    user.getX(), user.getY(), user.getZ(), queryBox);
        }

        if (target == null) {
            this.fail(world, player);
            return;
        }

        // Final range check against the actual target
        if (user.distanceToSqr(target) > (maxRange * maxRange)) {
            this.fail(world, player);
            return;
        }

        float damage = this.damage + this.bonusDamagePerLvl * lvl
                + this.bonusEnchantDamageMod * EnchantmentHelper.modifyDamage(serverWorld, stack, target,
                world.damageSources().playerAttack(player), 0);

        float knockback = this.knockbackPowerMod + this.bonusKnockbackModPerLvl * lvl;

        world.broadcastEntityEvent(user, EntityEvent.SONIC_CHARGE);

        Vec3 from = user.position().add(0.0, 1.6F, 0.0);
        Vec3 to   = target.getEyePosition();
        Vec3 dir  = to.subtract(from).normalize();

        double length = from.distanceTo(to);
        for (int i = 1; i < Mth.floor(length) + 7; i++) {
            Vec3 p = from.add(dir.scale(i));
            serverWorld.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        world.playSound(null, user.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 3.0F, 1.0F);

        target.hurt(world.damageSources().sonicBoom(user), damage);
        user.setLastHurtMob(target);

        double kbResist = target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        double vy = 0.5 * (1.0 - kbResist);
        double vxz = 2.5 * (1.0 - kbResist);
        Vec3 kb = new Vec3(dir.x * vxz, dir.y * vy, dir.z * vxz).scale(knockback);
        target.push(kb);

        stack.hurtAndBreak(2, player, WeaponUtil.getActiveHandSlot(player));
        this.applyItemCooldown(stack, player, Math.max(this.minCooldown, this.cooldown - lvl * this.reducedCooldownPerLvl));
    }


    public float getMaxRange(int lvl) {
        return this.maxTargetRange + this.bonusMaxRangePerLvl * lvl;
    }

    public float getSearchRange(int lvl) {
        return this.targetSearchRange + this.bonusTargetSearchRangePerLvl * lvl;
    }

    private void fail(Level world, Player player) {
        world.playSound(null, player.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1f, 1f);
        this.notifyRange(player);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        return List.of(
                Component.translatable("tooltip.soulsweapons.sonic_boom").withStyle(ChatFormatting.AQUA),
                Component.translatable("tooltip.soulsweapons.sonic_boom.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.sonic_boom.2", String.format("%.1f", this.getMaxRange(lvl))).withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.sonic_boom.3", String.format("%.1f", this.getSearchRange(lvl))).withStyle(ChatFormatting.GRAY)
        );
    }
}
