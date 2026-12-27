package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.soulsweaponry.registry.EntityRegistry;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MoonveilWave extends DamagingNoClipEntity implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private static final EntityDataAccessor<Integer> MODEL_ROTATION_X = SynchedEntityData.defineId(MoonveilWave.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> MODEL_TRANSLATION_Y = SynchedEntityData.defineId(MoonveilWave.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<String> TEXTURE_ID = SynchedEntityData.defineId(MoonveilWave.class, EntityDataSerializers.STRING);

    public MoonveilWave(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
    }

    public MoonveilWave(EntityType<? extends AbstractArrow> entityType, Level world, LivingEntity owner, int maxAge) {
        super(entityType, world, owner, maxAge);
    }

    public MoonveilWave(Level world, LivingEntity owner, int maxAge) {
        super(EntityRegistry.MOONVEIL_HORIZONTAL, world, owner, maxAge);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            for (int i = 0; i < this.getAreaParticleCount(); ++i) {
                this.level().addParticle(this.getAreaParticle(), this.getRandomX(0.75f), this.getRandomY(), this.getRandomZ(0.75f), 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    public void onClientRemoval() {
        super.onClientRemoval();
        for (int i = 0; i < this.getDespawnParticleCount(); ++i) {
            double d = 1D;
            float div = 4f;
            double e = this.level().getRandom().nextDouble() / div - d / (div*2);
            double f = this.level().getRandom().nextDouble() / div - d / (div*2);
            double g = this.level().getRandom().nextDouble() / div - d / (div*2);
            this.level().addParticle(this.getDespawnParticle(), this.getRandomX(0.75f), this.getRandomY(), this.getRandomZ(0.75f), e, f, g);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MODEL_ROTATION_X, 0);
        builder.define(MODEL_TRANSLATION_Y, 0f);
        builder.define(TEXTURE_ID, "moonveil_wave");
    }

    public void setModelRotationX(int degrees) {
        this.entityData.set(MODEL_ROTATION_X, degrees);
    }

    public int getModelRotationX() {
        return this.entityData.get(MODEL_ROTATION_X);
    }

    public void setModelTranslationY(float translationY) {
        this.entityData.set(MODEL_TRANSLATION_Y, translationY);
    }

    public float getModelTranslationY() {
        return this.entityData.get(MODEL_TRANSLATION_Y);
    }

    public void setTextureId(String textureId) {
        this.entityData.set(TEXTURE_ID, textureId);
    }

    public String getTextureId() {
        return this.entityData.get(TEXTURE_ID);
    }

    public void setTextureId(MoonveilTextures textureId) {
        this.setTextureId(textureId.toString().toLowerCase());
    }

    @Override
    public void applyDamageEffects(boolean wasHit, LivingEntity target) {

    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {

    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.factory;
    }

    public enum MoonveilTextures {
        MOONVEIL_WAVE, MOONLIGHT_PROJECTILE_BIG
    }
}
