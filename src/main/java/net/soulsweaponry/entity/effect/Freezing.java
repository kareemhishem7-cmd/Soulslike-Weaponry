package net.soulsweaponry.entity.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entitydata.FrostData;
import net.soulsweaponry.items.abilities.posthit.Permafrost;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.IAnimatedDeath;
import net.soulsweaponry.particles.ParticleHandler;

public class Freezing extends MobEffect {

    public Freezing() {
        super(MobEffectCategory.HARMFUL, 9238001);
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        int ticks = entity.getTicksFrozen();
        if (entity.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES) || entity.hasEffect(EffectRegistry.FROST_MOON)) {
            return false;
        }
        FrostData.addFrost(entity, (int) (ConfigConstructor.permafrost_effect_base_frost_buildup + ConfigConstructor.permafrost_effect_buildup_per_amp * (amplifier + 1)));
        entity.setIsInPowderSnow(true);
        entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze(), ticks + amplifier));
        if (!entity.level().isClientSide()) {
            ParticleHandler.singleParticle(entity.level(), ParticleTypes.SNOWFLAKE, entity.getRandomX(0.5D), entity.getRandomY(), entity.getRandomZ(0.5D), 0, 0, 0);
        }
        if (entity.isDeadOrDying()) {
            if (entity instanceof IAnimatedDeath animated) {
                if (animated.getDeathTicks() < 2) {
                    Permafrost.iceExplosion(entity.level(), entity.blockPosition(), entity, (amplifier + 1) * 1.5f, amplifier);
                }
            }
            else if (entity.deathTime < 2) {
                Permafrost.iceExplosion(entity.level(), entity.blockPosition(), entity, (amplifier + 1) * 1.5f, amplifier);
            }
        }
        return true;
    }
}
