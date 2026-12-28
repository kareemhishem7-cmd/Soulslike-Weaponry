package net.soulsweaponry.entity.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.items.armor.Hallowheart;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.IAnimatedDeath;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.util.GeckoLibUtil;

import java.util.Random;

public class WitheredDemon extends Monster implements GeoEntity, IAnimatedDeath {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    public int deathTicks;

    private static final EntityDataAccessor<Boolean> SWING_ARM = SynchedEntityData.defineId(WitheredDemon.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DEATH = SynchedEntityData.defineId(WitheredDemon.class, EntityDataSerializers.BOOLEAN);

    public WitheredDemon(EntityType<? extends WitheredDemon> entityType, Level world) {
        super(entityType, world);
        this.noCulling = true;
        this.xpReward = 20;
    }

    private PlayState predicate(AnimationState<?> state) {
        if (this.getDeath()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("death"));
        } else if (this.getSwingArm()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("attack"));
        } else if (this.isAggressive()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("walk"));
        } else {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("idle"));
        }
        
        return PlayState.CONTINUE;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SWING_ARM, false);
        builder.define(DEATH, false);
    }

    public boolean getSwingArm() {
        return this.entityData.get(SWING_ARM);
    }

    public void setSwingArm(boolean bl) {
        this.entityData.set(SWING_ARM, bl);
    }

    public boolean getDeath() {
        return this.entityData.get(DEATH);
    }

    public void setDeath(boolean bl) {
        this.entityData.set(DEATH, bl);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }

    public boolean fireImmune() {
        return true;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }
    
    @Override
	protected void registerGoals() {
        this.goalSelector.addGoal(1, new DemonAttackGoal(this, 1.7D, false));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true, target -> {
            boolean bl = true;
            for (ItemStack stack : target.getArmorSlots()) {
                if (stack.getItem() instanceof Hallowheart) {
                    bl = false;
                    break;
                }
            }
            return bl;
        }));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, WitherSkeleton.class, true));
        this.targetSelector.addGoal(3, (new HurtByTargetGoal(this)).setAlertOthers());
		super.registerGoals();
	}

    public static AttributeSupplier.Builder createDemonAttributes() {
        return Monster.createMonsterAttributes()
        .add(Attributes.FOLLOW_RANGE, 35D)
        .add(Attributes.MAX_HEALTH, BossConfig.withered_demon_health)
        .add(Attributes.ARMOR, BossConfig.withered_demon_armor)
        .add(Attributes.MOVEMENT_SPEED, 0.12D)
        .add(Attributes.ATTACK_DAMAGE, 12.0D)
        .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
        .add(Attributes.ATTACK_KNOCKBACK, 2.0D);
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader view) {
        BlockPos blockUnderEntity = new BlockPos(this.getBlockX(), this.getBlockY() - 1, this.getBlockZ());
        BlockPos positionEntity = new BlockPos(this.getBlockX(), this.getBlockY(), this.getBlockZ());
        BlockState state = this.level().getBlockState(positionEntity);
        return view.isUnobstructed(this) && !level().containsAnyLiquid(this.getBoundingBox())
            && state.getBlock().isPossibleToRespawnInThis(state)
            && !level().getBlockState(positionEntity.below()).is(Blocks.NETHER_WART_BLOCK)
            && level().getDifficulty() != Difficulty.PEACEFUL
            && level().getBlockState(positionEntity.below()).is(Blocks.CRIMSON_NYLIUM)
            && this.level().getBlockState(blockUnderEntity).isValidSpawn(view, blockUnderEntity, EntityRegistry.WITHERED_DEMON)
            && this.isSpawnable();
    }

    public boolean isSpawnable() {
        return ConfigConstructor.can_withered_demon_spawn;
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        this.setDeath();
    }

    @Override
    public void setDeath() {
        this.setDeath(true);
    }

    @Override
    public int getTicksUntilDeath() {
        return 40;
    }

    @Override
    public int getDeathTicks() {
        return this.deathTicks;
    }

    //Now the renderer won't recognize the variable deathTicks, so it won't turn red
    @Override
    public void tickDeath() {
        this.deathTicks++;
        if (this.deathTicks >= this.getTicksUntilDeath() && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EntityEvent.POOF);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        float f = this.getAttackDamage();
        float g = (int)f > 0 ? f / 2.0F + (float)this.random.nextInt((int)f) : f;
        DamageSource damageSource = this.damageSources().mobAttack(this);
        boolean bl = target.hurt(damageSource, g);
        if (bl) {
            double d = target instanceof LivingEntity livingEntity ? livingEntity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) : 0.0;
            double e = Math.max(0.0, 1.0 - d);
            target.setDeltaMovement(target.getDeltaMovement().add(0.0, 0.4F * e, 0.0));
            if (this.level() instanceof ServerLevel serverWorld) {
                EnchantmentHelper.doPostAttackEffects(serverWorld, target, damageSource);
            }
        }
        return bl;
    }

    public boolean canDisableShield() {
        return true;
    }

    static class DemonAttackGoal extends MeleeAttackGoal {
        private final WitheredDemon mob;
        private int attackStatus;

        public DemonAttackGoal(WitheredDemon mob, double speed, boolean pauseWhenMobIdle) {
            super(mob, speed, pauseWhenMobIdle);
            this.mob = mob;
        }

        private boolean canAttackTarget() {
            boolean bl = true;
            if (this.mob.getTarget() != null && this.mob.getLastHurtByMob() != this.mob.getTarget()) {
                for (ItemStack stack : this.mob.getTarget().getArmorSlots()) {
                    if (stack.getItem() instanceof Hallowheart) {
                        bl = false;
                        break;
                    }
                }
            }
            return bl;
        }

        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse() && this.canAttackTarget();
        }

        @Override
        public boolean canUse() {
            return super.canUse() && this.canAttackTarget();
        }

        @Override
        public void stop() {
            super.stop();
            this.mob.setAggressive(false);
            this.mob.setSwingArm(false);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            double attackDistance = this.getSquaredMaxAttackDistance(target);
            double squaredDistance = this.mob.distanceToSqr(target);
            if (squaredDistance <= attackDistance && this.getTicksUntilNextAttack() <= 0) {
                this.mob.setSwingArm(true);
            }

            if (this.mob.getSwingArm()) {
                this.attackStatus++;
                if (attackStatus == 10 && squaredDistance <= attackDistance) {
                    this.mob.doHurtTarget(target);
                }
                if (attackStatus >= 30) {
                    this.mob.setSwingArm(false);
                    this.attackStatus = 0;
                    this.resetAttackCooldown();
                }
            }
        }

        //TODO move this into parent class when it is made
        protected double getSquaredMaxAttackDistance(LivingEntity target) {
            float reach = this.mob.getBbWidth() * 2.0F;
            return reach * reach + target.getBbWidth();
        }
    }

    public void aiStep() {
        super.aiStep();
        Random random = new Random();
        double ran = random.nextDouble();
        if (ran < 0.05D) {
            this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY() + 1.4F, this.getZ(), ran - 0.025D, ran - 0.025D, ran - 0.025D);
        }
    }

    private float getAttackDamage() {
        return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundRegistry.DEMON_IDLE_EVENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundRegistry.DEMON_DAMAGE_EVENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundRegistry.DEMON_DEATH_EVENT;
    }

    protected SoundEvent getStepSound() {
        return SoundRegistry.DEMON_WALK_EVENT;
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return true;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(this.getStepSound(), 0.15F, 1.0F);
    }
}
