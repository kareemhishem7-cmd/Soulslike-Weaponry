package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.soulsweaponry.registry.SoundRegistry;

public class FogEntity extends NoClipEntity {

    public FogEntity(EntityType<? extends FogEntity> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            for (int i = 0; i < 60; ++i) {
                this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0.0D, 0.0D, 0.0D);
            }
        } else {
            for (Entity entity : this.level().getEntities(this, this.getBoundingBox())) {
                if (entity instanceof LivingEntity living) {
                    living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0));
                }
            }
            if (this.tickCount % 10 == 0) {
                this.playSound(SoundRegistry.ENGULF, 0.4f, 1f);
            }
        }
        if (this.tickCount > 100) {
            this.discard();
        }
    }
}
