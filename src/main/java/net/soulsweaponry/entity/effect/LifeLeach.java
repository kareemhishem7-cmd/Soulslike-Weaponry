package net.soulsweaponry.entity.effect;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.util.ModTags;

public class LifeLeach extends MobEffect {

    public LifeLeach() {
        super(MobEffectCategory.BENEFICIAL, 0x452773);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int k = 40 >> amplifier;
         if (k > 0) {
            return duration % k == 0;
         } else {
            return true;
         }
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        LivingEntity target = entity.getLastHurtMob();
        if (entity.level().isClientSide()) {
            for (int i = 0; i < 6; i++) {
                entity.level().addParticle(ParticleRegistry.DARK_STAR, entity.getRandomX(1D), entity.getY(0.5) + entity.getRandom().nextDouble() * 2 - 1D, entity.getRandomZ(1D), 0, 0, 0);
            }
        }
        if (target != null) {
            for (MobEffectInstance instance : target.getActiveEffects()) {
                Holder<MobEffect> effect = instance.getEffect();
                if (effect.is(ModTags.Effects.DAMAGE_OVER_TIME)) {
                    entity.heal(1);
                    break;
                }
            }
        }
        return true;
    }
}
