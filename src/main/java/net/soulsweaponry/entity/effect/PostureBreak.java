package net.soulsweaponry.entity.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.soulsweaponry.registry.EffectRegistry;

public class PostureBreak extends MobEffect {

    public PostureBreak() {
        super(MobEffectCategory.HARMFUL, 0x1c0000);
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        super.onEffectStarted(entity, amplifier);
        if (entity.level().isClientSide) {
            return;
        }
        int duration = entity.hasEffect(EffectRegistry.POSTURE_BREAK) ? entity.getEffect(EffectRegistry.POSTURE_BREAK).getDuration() : 60;
        entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 3));
        entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 9));
        entity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, duration, 9));
    }
}
