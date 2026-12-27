package net.soulsweaponry.entity.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class VeilOfFire extends MobEffect {

    public VeilOfFire() {
        super(MobEffectCategory.NEUTRAL, 0xfa8500);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int i = 30 >> amplifier;
        if (i > 0) {
            return duration % i == 0;
        } else {
            return true;
        }
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        for (Entity target : entity.level().getEntities(entity, entity.getBoundingBox().inflate(1.5D))) {
            target.hurt(entity.damageSources().inFire(), 2f + amplifier);
            target.igniteForSeconds(2 + amplifier);
        }
        if (entity.level() instanceof ServerLevel serverWorld) {
            for (int i = 0; i < 8; i++) {
                serverWorld.sendParticles(ParticleTypes.FLAME, entity.getRandomX(1D), entity.getY(0.5) + entity.getRandom().nextDouble() * 2 - 1D, entity.getRandomZ(1D), 1, 0, 0, 0, 0);
            }
        }
        if (entity instanceof Player player) {
            if (!player.isCreative()) {
                entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0));
            }
        } else {
            entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0));
        }
        return true;
    }
}