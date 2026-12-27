package net.soulsweaponry.entity.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.registry.SoundRegistry;

import java.util.Random;

public class Stormveil extends MobEffect {

    private static final Random RAND = new Random();

    public Stormveil() {
        super(MobEffectCategory.BENEFICIAL, 0x82f3ff);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % RAND.nextInt(15, 40) == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level() instanceof ServerLevel serverWorld) {
            for (int i = 0; i < 40; i++) {
                serverWorld.sendParticles(ParticleRegistry.SOUL_SPARK, entity.getRandomX(1D), entity.getY(0.5) + entity.getRandom().nextDouble() * 2 - 1D, entity.getRandomZ(1D), 1, 0, 0, 0, 0);
            }
        }
        entity.playSound(SoundRegistry.STORMVEIL_AMBIENT, 1f, 1f);
        return true;
    }
}
