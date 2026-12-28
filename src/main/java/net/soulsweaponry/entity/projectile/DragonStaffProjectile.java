package net.soulsweaponry.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entity.AreaEffectSphere;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.EntityRegistry;

import java.util.List;

public class DragonStaffProjectile extends DragonFireball {

    private float radius = 2f;
    private int maxAge = 100;
    private int duration = 200;
    private float radiusGrowth = 1f;
    private int effectDuration = 50;
    private int effectAmp = (int) ConfigConstructor.dragon_staff_projectile_cloud_effect_amp;

    public DragonStaffProjectile(EntityType<? extends DragonStaffProjectile> entityType, Level world) {
        super(entityType, world);
    }

    public DragonStaffProjectile(Level world, LivingEntity user) {
        super(EntityRegistry.DRAGON_STAFF_PROJECTILE, world);
        this.setOwner(user);
        this.setRot(user.getYRot(), user.getXRot());
    }

    @Override
    protected void onHit(HitResult hitResult) {
        HitResult.Type type = hitResult.getType();
        if (type == HitResult.Type.ENTITY) {
            this.onHitEntity((EntityHitResult)hitResult);
            this.level().gameEvent(GameEvent.PROJECTILE_LAND, hitResult.getLocation(), GameEvent.Context.of(this, null));
        } else if (type == HitResult.Type.BLOCK) {
            BlockHitResult blockHitResult = (BlockHitResult)hitResult;
            this.onHitBlock(blockHitResult);
            BlockPos blockPos = blockHitResult.getBlockPos();
            this.level().gameEvent(GameEvent.PROJECTILE_LAND, blockPos, GameEvent.Context.of(this, this.level().getBlockState(blockPos)));
        }
        this.detonate();
    }

    private void detonate() {
        if (!this.level().isClientSide()) {
            List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0, 2.0, 4.0));
            AreaEffectSphere areaEffectCloudEntity = new AreaEffectSphere(this.level(), this.getX(), this.getY(), this.getZ());
            Entity entity = this.getOwner();
            if (entity instanceof LivingEntity) {
                areaEffectCloudEntity.setOwner((LivingEntity)entity);
            }
            areaEffectCloudEntity.setParticleType(ParticleTypes.DRAGON_BREATH);
            areaEffectCloudEntity.setRadius(this.radius);
            areaEffectCloudEntity.setDuration(this.duration);
            areaEffectCloudEntity.setRadiusGrowth(this.radiusGrowth / (float) areaEffectCloudEntity.getDuration());
            areaEffectCloudEntity.addEffect(new MobEffectInstance(EffectRegistry.HALLOWED_DRAGON_MIST, this.effectDuration, this.effectAmp));
            if (!list.isEmpty()) {
                for (LivingEntity livingEntity : list) {
                    double d = this.distanceToSqr(livingEntity);
                    if (!(d < 16.0)) continue;
                    areaEffectCloudEntity.setPos(livingEntity.getX(), livingEntity.getY(), livingEntity.getZ());
                    break;
                }
            }
            this.level().levelEvent(LevelEvent.PARTICLES_DRAGON_FIREBALL_SPLASH, this.blockPosition(), this.isSilent() ? -1 : 1);
            this.level().addFreshEntity(areaEffectCloudEntity);
            this.discard();
        }
    }

    public void setCloudRadius(float radius) {
        this.radius = radius;
    }

    public void setProjectileMaxAge(int maxAge) {
        this.maxAge = maxAge;
    }

    public void setCloudDuration(int duration) {
        this.duration = duration;
    }

    public void setEffectAmp(int effectAmp) {
        this.effectAmp = effectAmp;
    }

    public void setEffectDuration(int effectDuration) {
        this.effectDuration = effectDuration;
    }

    public void setCloudRadiusGrowth(float radiusGrowth) {
        this.radiusGrowth = radiusGrowth;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > this.maxAge) {
            this.detonate();
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("sphereRadius")) {
            this.radius = nbt.getFloat("sphereRadius");
        }
        if (nbt.contains("projectileMaxAge")) {
            this.maxAge = nbt.getInt("projectileMaxAge");
        }
        if (nbt.contains("cloudDuration")) {
            this.duration = nbt.getInt("cloudDuration");
        }
        if (nbt.contains("cloudRadiusGrowth")) {
            this.radius = nbt.getFloat("cloudRadiusGrowth");
        }
        if (nbt.contains("effectDuration")) {
            this.effectDuration = nbt.getInt("effectDuration");
        }
        if (nbt.contains("effectAmp")) {
            this.effectAmp = nbt.getInt("effectAmp");
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putFloat("sphereRadius", this.radius);
        nbt.putInt("projectileMaxAge", this.maxAge);
        nbt.putInt("cloudDuration", this.duration);
        nbt.putFloat("cloudRadiusGrowth", this.radiusGrowth);
        nbt.putInt("effectDuration", this.effectDuration);
        nbt.putInt("effectAmp", this.effectAmp);
    }
}
