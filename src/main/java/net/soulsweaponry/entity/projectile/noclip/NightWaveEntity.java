package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.registry.SoundRegistry;

import java.util.List;

public class NightWaveEntity extends NoClipEntity {

    public NightWaveEntity(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            for (int i = 0; i < 40; ++i) {
                this.level().addParticle(ParticleRegistry.NIGHTFALL_PARTICLE, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0.0D, 0.0D, 0.0D);
            }
        } else {
            if (this.tickCount % 4 == 0) {
                List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.2D));
                for (LivingEntity living : list) {
                    if (this.getOwner() instanceof LivingEntity) {
                        living.hurt(this.level().damageSources().mobProjectile(this, (LivingEntity) this.getOwner()), (float) this.getBaseDamage());
                    } else {
                        living.hurt(this.level().damageSources().mobProjectile(this, null), 20f * BossConfig.night_prowler_damage_modifier);
                    }
                }
            }
            if (this.tickCount % 10 == 0) {
                this.playSound(SoundRegistry.MOONLIGHT_BIG_EVENT, 0.4f, 0.75f);
            }
        }
        if (this.tickCount > 15) {
            this.discard();
        }
    }
}
