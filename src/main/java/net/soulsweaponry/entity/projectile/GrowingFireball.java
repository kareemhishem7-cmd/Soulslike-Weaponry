package net.soulsweaponry.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.entity.AreaEffectSphere;
import net.soulsweaponry.entity.mobs.DayStalker;
import net.soulsweaponry.entity.mobs.NightProwler;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.entitydata.ParryData;
import org.jetbrains.annotations.Nullable;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.util.GeckoLibUtil;

import java.util.Optional;
import java.util.UUID;

public class GrowingFireball extends UntargetableFireball implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private int maxAge = 126;
    private boolean hasChangedCourse;
    private static final EntityDataAccessor<Optional<UUID>> TARGET_UUID = SynchedEntityData.defineId(GrowingFireball.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(GrowingFireball.class, EntityDataSerializers.FLOAT);
    private float radiusGrowth;

    public GrowingFireball(EntityType<? extends GrowingFireball> entityType, Level world) {
        super(entityType, world);
    }

    public GrowingFireball(Level world, Entity owner) {
        super(EntityRegistry.GROWING_FIREBALL_ENTITY, world);
        this.setOwner(owner);
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && !(entity instanceof DayStalker) && !(entity instanceof NightProwler);
    }

    @Override
    public void tick() {
        super.tick();
        float radius = this.getRadius();
        if (level().isClientSide() && this.random.nextBoolean()) {
            int points = Mth.floor(this.getRadius() * 4f);
            AreaEffectSphere.randomParticleBox(this.level(), this.getX(), this.getY() + this.getRadius()/2, this.getZ(), points, this.getRadius() * 0.5f, ParticleTypes.FLAME, this.random);
        }
        if (this.radiusGrowth != 0.0F) {
            radius += this.radiusGrowth;
            if (radius < 0.5F) {
                this.discard();
                return;
            }
            this.setRadius(radius);
        }
        Entity target;
        if (!this.level().isClientSide() && this.tickCount >= this.getMaxAge() && !this.hasChangedCourse && (target = this.getSavedTarget((ServerLevel) this.level())) != null) {
            double f = target.getX() - this.getX();
            double g = target.getY(0.5) - (this.getY(0.5D));
            double h = target.getZ() - this.getZ();
            this.shoot(f, g, h, 1f, 1f);
            this.hasChangedCourse = true;
        }
        if (this.tickCount >= this.getMaxAge() * 3) {
            this.detonate();
        }
        if (!(this.getOwner() instanceof DayStalker) && !this.level().isClientSide()) {
            for (Entity entity : this.level().getEntities(this, this.getBoundingBox())) {
                if (!this.ownedBy(entity) && entity instanceof LivingEntity) {
                    this.detonate();
                }
            }
        }
    }

    public float getExplosionPower() {
        return 1f + this.getRadius();
    }

    @Override
    protected float getInertia() {
        return 1f;
    }

    @Override
    protected void onHit(HitResult hitResult) {
        HitResult.Type type = hitResult.getType();
        if (type == HitResult.Type.ENTITY) {
            if (((EntityHitResult) hitResult).getEntity() instanceof Player player) {
                if (ParryData.successfulParry(player, false, this.damageSources().explosion(this, this.getOwner()))) {
                    if (!this.level().isClientSide()) {
                        Vec3 vec3d = player.getLookAngle();
                        this.setDeltaMovement(vec3d);
                        this.assignDirectionalMovement(vec3d, 0.1);
                        this.setOwner(player);
                        return;
                    }
                }
            }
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
            boolean bl = this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), this.getExplosionPower(), bl, Level.ExplosionInteraction.MOB);
            this.discard();
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TARGET_UUID, Optional.empty());
        builder.define(RADIUS, 0.5F);
    }

    public void setRadius(float radius) {
        if (!this.level().isClientSide()) {
            this.getEntityData().set(RADIUS, Mth.clamp(radius, 0.0F, 32.0F));
        }
    }

    public void refreshDimensions() {
        double d = this.getX();
        double e = this.getY();
        double f = this.getZ();
        super.refreshDimensions();
        this.setPos(d, e, f);
    }

    public float getRadius() {
        return this.getEntityData().get(RADIUS);
    }

    public void setTargetUuid(@Nullable UUID uuid) {
        this.entityData.set(TARGET_UUID, Optional.ofNullable(uuid));
    }

    public UUID getTargetUuid() {
        return this.entityData.get(TARGET_UUID).orElse(null);
    }

    @Nullable
    public Entity getSavedTarget(ServerLevel world) {
        return world.getEntity(this.getTargetUuid());
    }

    public void setMaxAge(int age) {
        this.maxAge = age;
    }

    public int getMaxAge() {
        return this.maxAge;
    }

    public void setRadiusGrowth(float radiusGrowth) {
        this.radiusGrowth = radiusGrowth;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("MaxAge", this.getMaxAge());
        if (this.getTargetUuid() != null) {
            nbt.putUUID("TargetUuid", this.getTargetUuid());
        }
        nbt.putBoolean("ChangedCourse", this.hasChangedCourse);
        nbt.putFloat("RadiusPerTick", this.radiusGrowth);
        nbt.putFloat("Radius", this.getRadius());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("MaxAge")) {
            this.setMaxAge(nbt.getInt("MaxAge"));
        }
        UUID uUID = null;
        if (nbt.hasUUID("TargetUuid")) {
            uUID = nbt.getUUID("TargetUuid");
        }
        if (uUID != null) {
            try {
                this.setTargetUuid(uUID);
            } catch (Throwable ignored) {}
        }
        if (nbt.contains("ChangedCourse")) {
            this.hasChangedCourse = nbt.getBoolean("ChangedCourse");
        }
        if (nbt.contains("RadiusPerTick")) {
            this.radiusGrowth = nbt.getFloat("RadiusPerTick");
        }
        if (nbt.contains("Radius")) {
            this.setRadius(nbt.getFloat("Radius"));
        }
    }

    private PlayState predicate(AnimationTest<?> event){
        event.controller().setAnimation(RawAnimation.begin().then("spin2", Animation.LoopType.LOOP));
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>("controller", 0, this::predicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.factory;
    }
}
