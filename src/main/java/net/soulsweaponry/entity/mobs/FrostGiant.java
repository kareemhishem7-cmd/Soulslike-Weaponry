package net.soulsweaponry.entity.mobs;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.items.abilities.posthit.Permafrost;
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

public class FrostGiant extends Remnant implements GeoEntity, IAnimatedDeath {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    public int deathTicks;
    private static final EntityDataAccessor<Boolean> SMASH = SynchedEntityData.defineId(FrostGiant.class, EntityDataSerializers.BOOLEAN);

    public FrostGiant(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
        this.setTame(false, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new FrostGiantGoal(this));
        this.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.0D, 10.0F, 5.0F));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true, entity -> !this.isTame()
                || !(this.getOwner() instanceof Player)));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Mob.class, true,
                entity -> this.isTame() && entity instanceof Enemy && !(entity instanceof Creeper) && !this.isAlliedTo(entity)));
        /* For when the other boss that summons this is implemented.
        * if (!this.isTamed()) {
            this.targetSelector.add(5, new RevengeGoal(this, EndBoss.class).setGroupRevenge());
        } else {
            this.targetSelector.add(5, new RevengeGoal(this).setGroupRevenge());
        }*/
        this.targetSelector.addGoal(5, new HurtByTargetGoal(this).setAlertOthers());
    }

    private PlayState predicate(AnimationState<?> state) {
        if (this.isDeadOrDying()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("death"));
        } else if (this.isSmashing()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("attack"));
        } else {
            if (state.isMoving()) {
                state.getController().setAnimation(RawAnimation.begin().thenPlay("walk"));
            } else if (this.isOrderedToSit()) {
                state.getController().setAnimation(RawAnimation.begin().thenPlay("sitting_idle"));
            } else {
                state.getController().setAnimation(RawAnimation.begin().thenPlay("idle"));
            }
        }
        return PlayState.CONTINUE;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float x = amount;
        if (source.is(DamageTypes.FREEZE)) return false;
        if (this.isFireDamage(source)) {
            x *= 2;
        }
        return super.hurt(source, x);
    }

    @Override
    public void die(DamageSource damageSource) {
        Permafrost.iceExplosion(this.level(), this.blockPosition(), this, 3f, 1);
        super.die(damageSource);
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

    @Override
    public int getTicksUntilDeath() {
        return 30;
    }

    @Override
    public int getDeathTicks() {
        return this.deathTicks;
    }

    @Override
    public void setDeath() {}

    private boolean isFireDamage(DamageSource source) {
        return source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE) || source.is(DamageTypes.FIREBALL);
    }

    public boolean isSmashing() {
        return this.entityData.get(SMASH);
    }

    public void setSmash(boolean bl) {
        this.entityData.set(SMASH, bl);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SMASH, false);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.factory;
    }

    public static AttributeSupplier.Builder createGiantAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 30D)
                .add(Attributes.MAX_HEALTH, BossConfig.frost_giant_health)
                .add(Attributes.MOVEMENT_SPEED, 0.20D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 3.0D)
                .add(Attributes.ARMOR, BossConfig.frost_giant_armor)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0D);
    }

    @Override
    public void tick() {
        super.tick();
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
    public int getSoulAmount() {
        return 5;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.HUSK_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.DROWNED_DEATH;
    }

    @Override
    public void initEquip() {}

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    static class FrostGiantGoal extends MeleeAttackGoal{
        private final FrostGiant mob;
        private int attackStatus;

        public FrostGiantGoal(FrostGiant mob) {
            super(mob, 1D, false);
            this.mob = mob;
        }

        @Override
        public boolean canUse() {
            if (this.mob.isTame() && this.mob.isOrderedToSit()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (this.mob.isTame() && this.mob.isOrderedToSit()) return false;
            return super.canContinueToUse();
        }

        @Override
        public void stop() {
            this.mob.setSmash(false);
            this.attackStatus = 0;
            super.stop();
        }

        @Override
        public void tick() {
            super.tick();
            LivingEntity target = this.mob.getTarget();
            if (target != null) {
                double distanceToEntity = this.mob.distanceToSqr(target);
                double d = this.getSquaredMaxAttackDistance(target);
                if (distanceToEntity <= d && this.getTicksUntilNextAttack() <= 0 && !this.mob.isSmashing()) {
                    this.mob.setSmash(true);
                }
                if (this.mob.isSmashing()) {
                    this.attackStatus++;
                    this.mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 2, 20));
                    if (this.attackStatus == 32) {
                        for (Entity entity : this.mob.level().getEntities(this.mob, this.mob.getBoundingBox().inflate(3.5D))) {
                            if (entity instanceof LivingEntity living && !this.isOwner(living)) {
                                if (this.mob.doHurtTarget(living)) living.addEffect(new MobEffectInstance(EffectRegistry.FREEZING, 60, 0));
                            }
                        }
                        if (!this.mob.level().isClientSide) {
                            ParticleHandler.particleOutburstMap(mob.level(), 150, mob.getX(), mob.getY(), mob.getZ(), ParticleEvents.ICE_SMASH_MAP, 1f);
                        }
                        this.mob.level().playSound(null, this.mob.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1f, 1f);
                        this.mob.level().playSound(null, this.mob.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1f, .5f);
                        this.mob.level().playSound(null, this.mob.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1f, 1f);
                    }
                    if (attackStatus >= 51) {
                        this.mob.setSmash(false);
                        this.attackStatus = 0;
                        this.resetAttackCooldown();
                    }
                }
            }
        }

        private boolean isOwner(LivingEntity entity) {
            return this.mob.getOwner() != null && this.mob.isOwnedBy(entity);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {}

        //TODO move this into parent class when it is made
        protected double getSquaredMaxAttackDistance(LivingEntity target) {
            float reach = this.mob.getBbWidth() * 2.0F;
            return reach * reach + target.getBbWidth();
        }
    }
}
