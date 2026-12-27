package net.soulsweaponry.entity.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.soulsweaponry.registry.DamageSourceRegistry;

public class HallowedDragonMist extends MobEffect {

    public HallowedDragonMist() {
        super(MobEffectCategory.NEUTRAL, 0xa915d6);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int k = 50 >> amplifier;
        if (k > 0) {
            return duration % k == 0;
        } else {
            return true;
        }
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity instanceof Player || (entity instanceof OwnableEntity tamed && tamed.getOwner() instanceof Player)) {
            if (entity.getHealth() < entity.getMaxHealth()) {
                entity.heal(amplifier + 1);
            }
        } else {
            entity.hurt(DamageSourceRegistry.create(entity.level(), DamageSourceRegistry.DRAGON_MIST), 2.0F + (float) amplifier);
        }
        return true;
    }
}
