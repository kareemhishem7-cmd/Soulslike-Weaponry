package net.soulsweaponry.entity.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class Bloodthirsty extends MobEffect {

    public Bloodthirsty() {
        super(MobEffectCategory.NEUTRAL, 0x630109);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % Math.max(40 - amplifier * 10, 20) == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        entity.hurt(entity.level().damageSources().wither(), 1f);
        return true;
    }
}
