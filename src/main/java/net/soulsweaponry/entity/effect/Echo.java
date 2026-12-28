package net.soulsweaponry.entity.effect;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.entitydata.EchoDamageData;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.DamageSourceRegistry;
import net.soulsweaponry.registry.ParticleRegistry;

public class Echo extends MobEffect {

    public Echo() {
        super(MobEffectCategory.HARMFUL, 0x004234);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        float damage = EchoDamageData.getEchoDamage(entity) * ((amplifier * 0.5f) + 1);
        if (damage <= 0) {
            return false;
        }
        entity.hurt(DamageSourceRegistry.create(entity.level(), DamageSourceRegistry.MAGIC_DAMAGE_BYPASS_COOLDOWN), damage);
        EchoDamageData.setEchoDamage(entity, 0);

        entity.level().playSound(null, entity.blockPosition(), SoundEvents.SCULK_SHRIEKER_BREAK, SoundSource.HOSTILE, 5f, 2f);
        entity.level().playSound(null, entity.blockPosition(), SoundEvents.SCULK_SHRIEKER_BREAK, SoundSource.HOSTILE, 5f, 1f);
        entity.level().playSound(null, entity.blockPosition(), SoundEvents.GHAST_DEATH, SoundSource.HOSTILE, 1f, 2f);
        if (!entity.level().isClientSide()) {
            ParticleHandler.particleOutburst(entity.level(), 20, entity.getRandomX(0.5f), entity.getY(0.5f), entity.getRandomZ(0.5f), ParticleRegistry.ECHO_SMOKE, new Vec3(1, 1, 1), 0.5f);
            ParticleHandler.singleParticle(entity.level(), ParticleRegistry.ECHO_SWEEP_ATTACK, entity.getRandomX(0.5f), entity.getY(0.5f), entity.getRandomZ(0.5f), 0, 0, 0);
            ParticleHandler.singleParticle(entity.level(), ParticleRegistry.ECHO_SWEEP_ATTACK, entity.getRandomX(0.5f), entity.getY(0.5f), entity.getRandomZ(0.5f), 0, 0, 0);
        }
        return true;
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        super.onEffectStarted(entity, amplifier);
        EchoDamageData.setEchoDamage(entity, 0);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration == 1;
    }
}
