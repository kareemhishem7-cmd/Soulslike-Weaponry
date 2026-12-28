package net.soulsweaponry.items.abilities.usagetick;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.registry.DamageSourceRegistry;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record DragonMist(boolean healMobsOwnedByOthers, float baseDamageOrHeal, float bonusDamagePerLvl,
                         int mistEffectDuration, int mistEffectAmp, int maxUseTime, int bonusMaxUseTimePerLvl,
                         int minCooldown, int cooldown, int reducedCooldownPerLvl
) implements IChargeUsageTicks {

    @Override
    public void usageTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (remainingUseTicks > 0) {
            Vec3 pov = user.getLookAngle();
            Vec3 area = pov.scale(10).add(user.position());
            Vec3i on = new Vec3i((int) area.x(), (int) area.y(), (int) area.z());
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            float healOrDamage = this.baseDamageOrHeal + this.bonusDamagePerLvl * lvl;
            for (Entity entity : world.getEntities(user, new AABB(user.position().add(0, 2, 0), new BlockPos(on).getCenter()))) {
                if (entity instanceof LivingEntity living) {
                    // Heal tamed entities with an owner, including those not owned by the user if config is true
                    if (entity instanceof OwnableEntity tameable && tameable.getOwnerUUID() != null && (tameable.getOwnerUUID().equals(user.getUUID()) || this.healMobsOwnedByOthers)) {
                        if (world.isClientSide() && living.getHealth() < living.getMaxHealth()) {
                            world.addParticle(ParticleTypes.HEART, living.getRandomX(0.5), living.getRandomY(), living.getRandomZ(0.5), 0, 0, 0);
                        }
                        living.heal(healOrDamage);
                    } else {
                        living.hurt(DamageSourceRegistry.create(world, DamageSourceRegistry.DRAGON_MIST, user), healOrDamage);
                    }
                    living.addEffect(new MobEffectInstance(EffectRegistry.HALLOWED_DRAGON_MIST, this.mistEffectDuration, this.mistEffectAmp));
                }
            }
            if (world.isClientSide()) {
                float height = user.isShiftKeyDown() ? 1.5f : 1.75f;
                Vec3 origin = user.position().add(pov.scale(1.0)).add(0, height, 0);
                for (int k = 0; k < 8; k++) {
                    double rx = user.getRandom().nextDouble() - 0.5;
                    double ry = user.getRandom().nextDouble() - 0.5;
                    double rz = user.getRandom().nextDouble() - 0.5;
                    double spread = 0.5; // bigger = wider cone
                    Vec3 jitter = new Vec3(rx, ry, rz).scale(spread);
                    Vec3 vel = pov.normalize().scale(1.0).add(jitter);

                    world.addParticle(ParticleRegistry.PURPLE_FLAME, true, origin.x, origin.y, origin.z,
                            vel.x, vel.y, vel.z);
                    world.addParticle(ParticleTypes.DRAGON_BREATH, true, origin.x, origin.y, origin.z,
                            vel.x, vel.y, vel.z);
                }
            }
        } else {
            user.releaseUsingItem();
        }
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
    public int getCooldown(ItemStack stack, int ticksUsed) {
        return Math.max(this.minCooldown, this.cooldown
                - WeaponUtil.getUpgradeLevel(stack) * this.reducedCooldownPerLvl
                - ticksUsed);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.vengeful_fog").withStyle(ChatFormatting.LIGHT_PURPLE),
                Component.translatable("tooltip.soulsweapons.vengeful_fog.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.vengeful_fog.2").withStyle(ChatFormatting.GRAY)
        );
    }
}
