package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entitydata.PostureData;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.ParticleRegistry;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class GhostGlaiveEntity extends DamagingNoClipEntity implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private int postureLoss = (int) ConfigConstructor.glaive_of_hodir_projectile_posture_loss;

    public GhostGlaiveEntity(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
        this.setAreaParticle(ParticleRegistry.SUN_PARTICLE);
        this.setAreaParticleCount((byte) 20);
    }

    public GhostGlaiveEntity(Level world, LivingEntity owner, int maxAge) {
        super(EntityRegistry.GHOST_GLAIVE_TYPE, world, owner, maxAge);
        this.setAreaParticle(ParticleRegistry.SUN_PARTICLE);
        this.setAreaParticleCount((byte) 20);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            for (int i = 0; i < this.getAreaParticleCount(); ++i) {
                this.level().addParticle(this.getAreaParticle(), this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    public void applyDamageEffects(boolean wasHit, LivingEntity target) {
        PostureData.addPostureLoss(target, this.postureLoss);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {

    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    public void setPostureLoss(int postureLoss) {
        this.postureLoss = postureLoss;
    }

    public int getPostureLoss() {
        return this.postureLoss;
    }
}
