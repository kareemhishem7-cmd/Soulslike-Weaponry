package net.soulsweaponry.entity.mobs;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.registry.SoundRegistry;
import org.jetbrains.annotations.Nullable;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;

public class WarmthEntity extends TamableAnimal implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private static final EntityDataAccessor<Integer> STATES = SynchedEntityData.defineId(WarmthEntity.class, EntityDataSerializers.INT);

    public WarmthEntity(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
        this.xpReward = 10;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(4, new WarmthEntityGoal(this));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true, entity -> !this.isTame()
                || !(this.getOwner() instanceof Player)));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Mob.class, true,
                entity -> this.isTame() && entity instanceof Enemy && !(entity instanceof Creeper) && !this.isAlliedTo(entity)));
    }

    private PlayState attacks(AnimationState<?> state) {
        switch (this.getState()) {
            case 1 -> state.getController().setAnimation(RawAnimation.begin().then("attack", Animation.LoopType.LOOP));
            case 2 -> state.getController().setAnimation(RawAnimation.begin().then("buff", Animation.LoopType.LOOP));
            default -> state.getController().setAnimation(RawAnimation.begin().then("idle", Animation.LoopType.LOOP));
        }
        return PlayState.CONTINUE;
    }

    /**
     * Set the state for animations and attacks.
     * @param state 0 = idle, 1 == attack, 2 == buff
     */
    public void setState(int state) {
        this.entityData.set(STATES, state);
    }

    public int getState() {
        return this.entityData.get(STATES);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATES, 0);
    }

    public static AttributeSupplier.Builder createEntityAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 48D)
                .add(Attributes.MAX_HEALTH, BossConfig.warmth_health)
                .add(Attributes.ARMOR, BossConfig.warmth_armor)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.ATTACK_DAMAGE, 6D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 30D);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel world, AgeableMob entity) {
        return null;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>(this, "attacks", 0, this::attacks));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.factory;
    }

    @Override
    public void aiStep() {
        if (this.level().isClientSide) {
            this.level().addParticle(ParticleTypes.FLAME, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0.0, 0.0, 0.0);
        }
        super.aiStep();
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        if (this.level().isClientSide) {
            this.particleExplosion();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 1200) {
            this.kill();
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (this.level().isClientSide) {
            this.particleExplosion();
        }
        this.discard();
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundRegistry.WARMTH_DIE_EVENT;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.LAVA_POP;
    }

    @Override
    public boolean isSensitiveToWater() {
        return true;
    }

    private void particleExplosion() {
        double phi = Math.PI * (3. - Math.sqrt(5.));
        float points = 100f;
        for (int i = 0; i < points; i++) {
            double velocityY = 1 - (i/(points - 1)) * 2;
            double radius = Math.sqrt(1 - velocityY*velocityY);
            double theta = phi * i;
            double velocityX = Math.cos(theta) * radius;
            double velocityZ = Math.sin(theta) * radius;
            level().addParticle(ParticleTypes.FLAME, true, this.getX(), this.getY(0.5D), this.getZ(), velocityX*0.4f, velocityY*0.4f, velocityZ*0.4f);
        }
    }

    static class WarmthEntityGoal
            extends Goal {
        private final WarmthEntity entity;
        private int attackCooldown;
        private int attackStatus;

        public WarmthEntityGoal(WarmthEntity entity) {
            this.entity = entity;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity livingEntity = this.entity.getTarget();
            return livingEntity != null && livingEntity.isAlive() && this.entity.canAttack(livingEntity);
        }

        @Override
        public void stop() {
            this.reset();
        }

        private void reset() {
            this.entity.setState(0);
            this.attackCooldown = 60;
            this.attackStatus = 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.attackCooldown--;
            LivingEntity livingEntity = this.entity.getTarget();
            if (livingEntity == null) {
                return;
            }
            this.entity.getLookControl().setLookAt(livingEntity, 10.0f, 10.0f);
            if (this.attackCooldown < 0 && this.entity.getState() == 0) {
                int rand = this.entity.random.nextInt(5);
                this.entity.setState(rand == 1 ? 2 : 1);
            }
            switch (this.entity.getState()) {
                case 1 -> this.shootFire(livingEntity);
                case 2 -> this.buff();
            }
        }

        private void shootFire(LivingEntity livingEntity) {
            this.attackStatus++;
            double e = livingEntity.getX() - this.entity.getX();
            double f = livingEntity.getY(0.5) - this.entity.getY(0.5);
            double g = livingEntity.getZ() - this.entity.getZ();
            if (this.attackStatus == 7 || this.attackStatus == 15 || this.attackStatus == 21) {
                this.entity.level().playSound(null, this.entity.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1f, 1f);
                SmallFireball smallFireballEntity = new SmallFireball(this.entity.level(), this.entity, new Vec3(e, f, g));
                smallFireballEntity.setPos(smallFireballEntity.getX(), this.entity.getY(0.5f), smallFireballEntity.getZ());
                this.entity.level().addFreshEntity(smallFireballEntity);
            }
            if (this.attackStatus >= 28) {
                this.reset();
            }
        }

        private void buff() {
            this.attackStatus++;
            if (attackStatus == 1) this.entity.level().playSound(null, this.entity.blockPosition(), SoundEvents.GUARDIAN_ATTACK, SoundSource.HOSTILE, 1f, 1f);
            if (attackStatus == 30) this.entity.level().playSound(null, this.entity.blockPosition(), SoundRegistry.WARMTH_BUFF_EVENT, SoundSource.HOSTILE, 1f, 1f);
            if (this.attackStatus == 35) {
                boolean bl = this.entity.isTame() && this.entity.getOwner() != null;
                    for (Entity en : this.entity.level().getEntities(this.entity, this.entity.getBoundingBox().inflate(16D))) {
                        if (en instanceof LivingEntity living) {
                            if (bl && !(living instanceof Monster)) {
                                this.addEffects(living);
                            } else {
                                if (living instanceof Enemy) {
                                    this.addEffects(living);
                                }
                            }
                        }
                    }
                this.addEffects(this.entity);
            }
            if (this.attackStatus >= 40) {
                this.reset();
            }
        }

        private void addEffects(LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200, 0));
            living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
            living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0));
            living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0));
        }
    }
}
