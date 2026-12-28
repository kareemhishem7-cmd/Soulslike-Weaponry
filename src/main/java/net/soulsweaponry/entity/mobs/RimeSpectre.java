package net.soulsweaponry.entity.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.registry.DamageSourceRegistry;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.IAnimatedDeath;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import org.jetbrains.annotations.Nullable;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;

public class RimeSpectre extends Remnant implements GeoEntity, IAnimatedDeath {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    public int deathTicks;
    protected static final EntityDataAccessor<Boolean> CHARGING = SynchedEntityData.defineId(RimeSpectre.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Boolean> ATTACKING = SynchedEntityData.defineId(RimeSpectre.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Boolean> ATTACK_PARTICLE = SynchedEntityData.defineId(RimeSpectre.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<BlockPos> POS = SynchedEntityData.defineId(RimeSpectre.class, EntityDataSerializers.BLOCK_POS);

    public RimeSpectre(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
        this.moveControl = new SpectreMoveControl(this);
        this.setTame(false, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new RimeSpectreGoal(this));
        this.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.0D, 10.0F, 5.0F));
        this.goalSelector.addGoal(7, new Emerge());
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true, entity -> !this.isTame()
            || !(this.getOwner() instanceof Player)));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Mob.class, true,
                entity -> this.isTame() && entity instanceof Enemy && !this.isAlliedTo(entity)));
        this.targetSelector.addGoal(5, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.FREEZE)) return false;
        if (source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC) || source.is(DamageSourceRegistry.MAGIC_DAMAGE_BYPASS_COOLDOWN)) {
            return super.hurt(source, amount);
        }
        return super.hurt(source, amount * 0.1f);
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public int getSoulAmount() {
        return 5;
    }

    @Override
    public void initEquip() {}

    public static AttributeSupplier.Builder createSpectreAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 20D)
                .add(Attributes.MAX_HEALTH, BossConfig.rime_spectre_health)
                .add(Attributes.ARMOR, BossConfig.rime_spectre_armor)
                .add(Attributes.MOVEMENT_SPEED, 0.5D)
                .add(Attributes.ATTACK_DAMAGE, 10D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTACKING, false);
        builder.define(CHARGING, false);
        builder.define(ATTACK_PARTICLE, false);
        builder.define(POS, BlockPos.ZERO);
    }

    class SpectreMoveControl extends MoveControl {
        public SpectreMoveControl(RimeSpectre owner) {
            super(owner);
        }

        public void tick() {
            if (this.operation == Operation.MOVE_TO) {
                Vec3 vec3d = new Vec3(this.wantedX - RimeSpectre.this.getX(), this.wantedY - RimeSpectre.this.getY(), this.wantedZ - RimeSpectre.this.getZ());
                double d = vec3d.length();
                if (d < RimeSpectre.this.getBoundingBox().getSize()) {
                    this.operation = Operation.WAIT;
                    RimeSpectre.this.setDeltaMovement(RimeSpectre.this.getDeltaMovement().scale(0.5D));
                } else {
                    RimeSpectre.this.setDeltaMovement(RimeSpectre.this.getDeltaMovement().add(vec3d.scale(this.speedModifier * 0.05D / d)));
                    if (RimeSpectre.this.getTarget() == null) {
                        Vec3 vec3d2 = RimeSpectre.this.getDeltaMovement();
                        RimeSpectre.this.setYRot(-((float) Mth.atan2(vec3d2.x, vec3d2.z)) * 57.295776F);
                    } else {
                        double e = RimeSpectre.this.getTarget().getX() - RimeSpectre.this.getX();
                        double f = RimeSpectre.this.getTarget().getZ() - RimeSpectre.this.getZ();
                        RimeSpectre.this.setYRot(-((float)Mth.atan2(e, f)) * 57.295776F);
                    }
                    RimeSpectre.this.yBodyRot = RimeSpectre.this.getYRot();
                }

            }
        }
    }

    private PlayState predicate(AnimationState<?> state) {
        if (this.isDeadOrDying()) {
            state.getController().setAnimation(RawAnimation.begin().then("death", Animation.LoopType.HOLD_ON_LAST_FRAME));
        } else if (this.isOrderedToSit()) {
            state.getController().setAnimation(RawAnimation.begin().then("sit", Animation.LoopType.LOOP));
        } else if (this.getShooting()) {
            state.getController().setAnimation(RawAnimation.begin().then("attack", Animation.LoopType.PLAY_ONCE));
        } else {
            state.getController().setAnimation(RawAnimation.begin().then("idle", Animation.LoopType.LOOP));
        }
        return PlayState.CONTINUE;
    }

    private PlayState idle(AnimationState<?> state) {
        state.getController().setAnimation(RawAnimation.begin().then("idle", Animation.LoopType.LOOP));
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>(this, "idle", 0, this::idle));
        controllerRegistrar.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.factory;
    }

    public boolean getCharging() {
        return this.entityData.get(CHARGING);
    }

    public void setCharging(boolean charging) {
        this.entityData.set(CHARGING, charging);
    }

    public boolean getShooting() {
        return this.entityData.get(ATTACKING);
    }

    public void setShooting(boolean bl) {
        this.entityData.set(ATTACKING, bl);
    }

    public boolean getShootingParticle() {
        return this.entityData.get(ATTACK_PARTICLE);
    }

    public void setShootingParticle(boolean bl) {
        this.entityData.set(ATTACK_PARTICLE, bl);
    }

    public BlockPos getShootPos() {
        return this.entityData.get(POS);
    }

    public void setShootPos(BlockPos pos) {
        this.entityData.set(POS, pos);
    }

    @Override
    public void tick() {
        this.noPhysics = true;
        super.tick();
        this.noPhysics = false;
        this.setNoGravity(true);
        for (Entity entity : this.level().getEntities(this, this.getBoundingBox().inflate(6D))) {
            if (entity instanceof LivingEntity target && !this.isOwnedBy(target) && !this.isAlliedTo(target)) {
                target.addEffect(new MobEffectInstance(EffectRegistry.FREEZING, 20, 0));
            }
        }
        if (this.hasEffect(EffectRegistry.FREEZING)) this.removeEffect(EffectRegistry.FREEZING);
    }

    @Override
    public boolean addEffect(MobEffectInstance effect, @Nullable Entity source) {
        if (effect.getEffect().equals(EffectRegistry.FREEZING)) {
            return false;
        }
        return super.addEffect(effect, source);
    }

    @Override
    public void move(MoverType movementType, Vec3 movement) {
        super.move(movementType, movement);
        this.checkInsideBlocks();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D), 0.0D, 0.0D, 0.0D);
        if (this.getShootingParticle()) {
            BlockPos pos = this.getShootPos();
            double distanceToEntity = this.distanceToSqr(pos.getX(), pos.getY() + 0.5f, pos.getZ());
            for (int i = 0; i < 20; i++) {
                double e = pos.getX() - (this.getX());
                double f = pos.getY() + 0.5f - this.getY(1.0D);
                double g = pos.getZ() - this.getZ();
                double h = Math.sqrt(Math.sqrt(distanceToEntity)) * 0.5D;
                if (this.level().isClientSide) {
                    level().addParticle(ParticleTypes.SNOWFLAKE, this.getX(), this.getEyeY(), this.getZ(), (e + this.getRandom().nextGaussian() * h)/4f, (f + this.getRandom().nextGaussian())/4f, (g + this.getRandom().nextGaussian() * h)/4f);
                }
            }
        }
    }

    @Override
    public void tickDeath() {
        this.deathTicks++;
        if (this.deathTicks >= this.getTicksUntilDeath() && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EntityEvent.POOF);
            if (!level().isClientSide) {
                ParticleHandler.particleSphere(this.level(), 600, this.getX(), this.getY() + .5f, this.getZ(), ParticleEvents.ICE_PARTICLE, 1f);
            }
            this.level().playSound(null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1f, 1f);
            this.level().playSound(null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1f, .5f);
            this.remove(RemovalReason.KILLED);
        }
    }

    static class RimeSpectreGoal extends Goal {

        private final RimeSpectre mob;
        private int attackStatus;
        private int cooldown;

        public RimeSpectreGoal(RimeSpectre mob) {
            this.setFlags(EnumSet.of(Flag.MOVE));
            this.mob = mob;
        }

        public boolean canUse() {
            LivingEntity target = this.mob.getTarget();
            return !this.mob.isOrderedToSit() && target != null && target.isAlive() && this.mob.canAttack(target) && this.mob.getRandom().nextInt(7) == 0;
        }

        public boolean canContinueToUse() {
            return !this.mob.isOrderedToSit() && this.mob.getCharging() && this.mob.getTarget() != null && this.mob.getTarget().isAlive();
        }

        public void start() {
            LivingEntity livingEntity = this.mob.getTarget();
            if (livingEntity == null) return;
            Vec3 vec3d = livingEntity.getEyePosition();
            this.mob.getMoveControl().setWantedPosition(vec3d.x, vec3d.y, vec3d.z, 1.0D);
            this.mob.setCharging(true);
        }

        public void stop() {
            this.mob.setCharging(false);
            this.mob.setShooting(false);
            this.mob.setShootingParticle(false);
        }

        public boolean requiresUpdateEveryTick() {
            return true;
        }

        private void moveRandomSpot(Vec3 vec3d) {
            this.mob.getMoveControl().setWantedPosition(vec3d.x + this.mob.getRandom().nextInt(8) - 4, vec3d.y + this.mob.getRandom().nextInt(3), vec3d.z + this.mob.getRandom().nextInt(8) - 4, 1D);
        }

        public void tick() {
            this.cooldown = Math.max(this.cooldown - 1, 0);
            LivingEntity target = this.mob.getTarget();
            if (target != null && target.blockPosition() != null) {
                Vec3 vec3d = target.getEyePosition();
                if (this.cooldown > 0) {
                    this.moveRandomSpot(vec3d);
                }
                if (this.cooldown <= 0 && !this.mob.isInWall()) {
                    this.mob.setShooting(true);
                    this.frostBeam(target);
                }
            }
        }

        private void frostBeam(LivingEntity target) {
            attackStatus++;
            this.mob.setShootPos(target.blockPosition());
            this.mob.getLookControl().setLookAt(target);
            this.mob.getNavigation().stop();
            if (attackStatus >= 15) {
                this.mob.setShootingParticle(true);
                if (attackStatus % 2 == 0) {
                    AABB box = new AABB(target.position(), this.mob.position().add(0, 1, 0)).inflate(1D);
                    for (Entity entity : this.mob.level().getEntities(this.mob, box)) {
                        if (entity instanceof LivingEntity living && !this.mob.isOwnedBy(living) && !this.mob.isAlliedTo(living)) {
                            living.addEffect(new MobEffectInstance(EffectRegistry.FREEZING, 40, 2));
                            living.hurt(mob.level().damageSources().mobAttack(this.mob), 2f);
                        }
                    }
                }
            }
            if (attackStatus >= 40) {
                this.attackStatus = 0;
                this.cooldown = 40;
                this.mob.setShootingParticle(false);
                this.mob.setShooting(false);
            }
        }
    }

    class Emerge extends Goal {
        @Override
        public boolean canUse() {
            return RimeSpectre.this.getTarget() == null;
        }

        @Override
        public void tick() {
            if (RimeSpectre.this.getTarget() == null && this.isInsideWall()) {
                RimeSpectre.this.setDeltaMovement(0, 0.1f, 0);
            }
        }

        private boolean isInsideWall() {
            float f = RimeSpectre.this.getDimensions(Pose.STANDING).width() * 0.8f;
            AABB box = AABB.ofSize(RimeSpectre.this.getEyePosition(), f, 1.0E-6, f);
            return BlockPos.betweenClosedStream(box).anyMatch(pos -> {
                BlockState blockState = RimeSpectre.this.level().getBlockState(pos);
                return !blockState.isAir() && blockState.isSuffocating(RimeSpectre.this.level(), pos) && Shapes.joinIsNotEmpty(blockState.getCollisionShape(RimeSpectre.this.level(), pos).move(pos.getX(), pos.getY(), pos.getZ()), Shapes.create(box), BooleanOp.AND);
            });
        }
    }

    @Override
    public int getTicksUntilDeath() {
        return 15;
    }

    @Override
    public int getDeathTicks() {
        return this.deathTicks;
    }

    @Override
    public void setDeath() {}

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_HURT;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_HURT;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return false;
    }
}