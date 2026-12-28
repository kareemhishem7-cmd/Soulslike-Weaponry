package net.soulsweaponry.entity.projectile;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.AreaEffectSphere;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.util.GeckoLibUtil;

import java.util.List;

public class NightSkull extends ModPersistentProjectile implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);

    public NightSkull(EntityType<? extends NightSkull> entityType, Level world) {
        super(entityType, world);
        this.setBaseDamage(10D);
        this.setAllowArrowSticking(false);
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        super.onHitEntity(entityHitResult);
        if (entityHitResult.getEntity() instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(EffectRegistry.DECAY, 60, 0));
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
        }
        this.detonate();
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        this.detonate();
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundRegistry.NIGHT_SKULL_DIE;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        if (entity instanceof Projectile || this.ownedBy(entity)) {
            return false;
        }
        return super.canHitEntity(entity);
    }

    @Override
    public boolean isCurrentlyGlowing() {
        return BossConfig.night_prowler_eclipse_skulls_glow;
    }

    private void detonate() {
        if (!this.level().isClientSide) {
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), 2.0f, false, Level.ExplosionInteraction.MOB);
            List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0, 2.0, 4.0));
            AreaEffectSphere areaEffectCloudEntity = new AreaEffectSphere(this.level(), this.getX(), this.getY(), this.getZ());
            Entity entity = this.getOwner();
            if (entity instanceof LivingEntity) {
                areaEffectCloudEntity.setOwner((LivingEntity)entity);
            }
            areaEffectCloudEntity.setParticleAmountModifier(2f);
            areaEffectCloudEntity.setParticleType(ParticleRegistry.DARK_STAR);
            areaEffectCloudEntity.setRadius(0.5f);
            areaEffectCloudEntity.setDuration(80);
            areaEffectCloudEntity.setRadiusGrowth((2.5f - areaEffectCloudEntity.getRadius()) / (float)areaEffectCloudEntity.getDuration());
            areaEffectCloudEntity.addEffect(new MobEffectInstance(EffectRegistry.DECAY, 60, 0));
            areaEffectCloudEntity.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
            if (!list.isEmpty()) {
                for (LivingEntity livingEntity : list) {
                    double d = this.distanceToSqr(livingEntity);
                    if (!(d < 16.0)) continue;
                    areaEffectCloudEntity.setPos(livingEntity.getX(), livingEntity.getY(), livingEntity.getZ());
                    break;
                }
            }
            this.level().addFreshEntity(areaEffectCloudEntity);
            this.discard();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 100) {
            this.detonate();
        }
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    private PlayState idle(AnimationState<?> state) {
        state.getController().setAnimation(RawAnimation.begin().then("idle", Animation.LoopType.LOOP));
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>(this, "idle", 0, this::idle));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    @Override
    protected ItemStack getPickupItem() {
        return Items.WITHER_SKELETON_SKULL.getDefaultInstance();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return Items.WITHER_SKELETON_SKULL.getDefaultInstance();
    }

    @Override
    public boolean shouldAllowArrowSticking() {
        return false;
    }
}
