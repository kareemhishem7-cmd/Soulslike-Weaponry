package net.soulsweaponry.entity.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.soulsweaponry.entity.mobs.BossEntity;

public class Fear extends MobEffect {

    public Fear() {
        super(MobEffectCategory.HARMFUL, 0xc76700);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int k = 10 >> amplifier;
         if (k > 0) {
            return duration % k == 0;
         } else {
            return true;
         }
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!(entity instanceof BossEntity) && entity instanceof Mob target) {
            if (target.getTarget() != null) {
                target.setTarget(null);
            }
            double x = target.getX() + target.getRandom().nextIntBetweenInclusive(-25, 25);
            double z = target.getZ() + target.getRandom().nextIntBetweenInclusive(-25, 25);
            target.getNavigation().moveTo(x, target.getY(), z, 1.1f);
            return true;
        }
        return false;
    }
}
