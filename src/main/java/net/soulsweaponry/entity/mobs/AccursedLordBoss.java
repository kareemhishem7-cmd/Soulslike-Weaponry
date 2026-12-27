package net.soulsweaponry.entity.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.entity.*;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.ai.goal.AccursedLordGoal;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.CustomDeathHandler;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;

public class AccursedLordBoss extends BossEntity implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    public int deathTicks;
    private int spawnTicks;
    private static final EntityDataAccessor<Integer> ATTACKS = SynchedEntityData.defineId(AccursedLordBoss.class, EntityDataSerializers.INT);
    public ArrayList<BlockPos> lavaPos = new ArrayList<>();

    public AccursedLordBoss(EntityType<? extends AccursedLordBoss> entityType, Level world) {
        super(entityType, world, BossEvent.BossBarColor.RED);
    }

    @Override
    public boolean fireImmune() {
        return BossConfig.decaying_king_is_fire_immune;
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return BossConfig.decaying_king_has_inverted_heal_and_harm;
    }

    private PlayState attackAnimations(AnimationState<?> state) {
        switch (this.getAttackAnimation()) {
            case FIREBALLS, WITHERBALLS ->
                    state.getController().setAnimation(RawAnimation.begin().thenPlay("animation.model.shootFireMouth"));
            case HAND_SLAM ->
                    state.getController().setAnimation(RawAnimation.begin().thenPlay("animation.model.groundSlamHand"));
            case HEATWAVE ->
                    state.getController().setAnimation(RawAnimation.begin().thenPlay("animation.model.explosion"));
            case PULL -> state.getController().setAnimation(RawAnimation.begin().thenPlay("animation.model.pull"));
            case SPIN -> state.getController().setAnimation(RawAnimation.begin().thenPlay("animation.model.spin"));
            case SWORDSLAM ->
                    state.getController().setAnimation(RawAnimation.begin().thenPlay("animation.model.swordSlam"));
            case DEATH -> state.getController().setAnimation(RawAnimation.begin().thenPlay("animation.model.death"));
            case SPAWN -> state.getController().setAnimation(RawAnimation.begin().thenPlay("animation.model.spawn"));
            default -> state.getController().setAnimation(RawAnimation.begin().thenPlay("animation.model.idle"));
        }
        return PlayState.CONTINUE;
    }

    @Override
    public int getTicksUntilDeath() {
        return 150;
    }

    @Override
    public int getDeathTicks() {
        return this.deathTicks;
    }

    @Override
    public int getXp() {
        return (int) BossConfig.decaying_king_xp;
    }

    @Override
    public boolean isSpawning() {
        return this.getAttackAnimation().equals(AccursedLordAnimations.SPAWN);
    }

    @Override
    public SoundEvent getBossMusic() {
        return null;
    }

    @Override
    public boolean hasBossMusic() {
        return false;
    }

    @Override
    public void tickDeath() {
        this.deathTicks++;
        if (this.deathTicks >= this.getTicksUntilDeath() && !this.level().isClientSide) {
            this.level().broadcastEntityEvent(this, EntityEvent.POOF);
            CustomDeathHandler.deathExplosionEvent(this.level(), this.position(), SoundRegistry.DAWNBREAKER_EVENT, ParticleTypes.LARGE_SMOKE, ParticleTypes.FLAME);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
	protected void registerGoals() {
        this.goalSelector.addGoal(1, new AccursedLordGoal(this));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, ChaosMonarch.class, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, WitherSkeleton.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, WitherBoss.class, true));
        this.targetSelector.addGoal(5, (new HurtByTargetGoal(this)).setAlertOthers());
		super.registerGoals();
	}

    public static AttributeSupplier.Builder createDemonAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.FOLLOW_RANGE, 60D)
            .add(Attributes.MAX_HEALTH, BossConfig.decaying_king_health)
            .add(Attributes.MOVEMENT_SPEED, 0.15D)
            .add(Attributes.ATTACK_DAMAGE, 20.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
            .add(Attributes.ARMOR, BossConfig.decaying_king_armor)
            .add(Attributes.ATTACK_KNOCKBACK, 2.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTACKS, 9);
    }

    /**
     * Set attack with enum as parameter
     */
    public void setAttackAnimation(AccursedLordAnimations attack) {
        for (int i = 0; i < AccursedLordAnimations.values().length; i++) {
            if (AccursedLordAnimations.values()[i].equals(attack)) {
                this.entityData.set(ATTACKS, i);
            }
        }
    }

    /**
     * Set attack with an integer to easily set the data tracker value
     */
    public void setAttackAnimation(int random) {
        this.entityData.set(ATTACKS, random);
    }

    public void aiStep() {
        super.aiStep();

        if (this.isSpawning()) {
            this.spawnTicks++;
            
            for(int i = 0; i < 50; ++i) {
                RandomSource random = this.getRandom();
                BlockPos pos = this.blockPosition();
                double d = random.nextGaussian() * 0.05D;
                double e = random.nextGaussian() * 0.05D;
                double newX = random.nextDouble() - 0.5D + random.nextGaussian() * 0.15D + d;
                double newZ = random.nextDouble() - 0.5D + random.nextGaussian() * 0.15D + e;
                double newY = random.nextDouble() - 0.5D + random.nextDouble() * 0.5D;
                level().addParticle(ParticleTypes.FLAME, pos.getX(), pos.getY(), pos.getZ(), newX/2, newY/6, newZ/2);
                level().addParticle(ParticleTypes.LARGE_SMOKE, pos.getX(), pos.getY(), pos.getZ(), newX/2, newY/6, newZ/2);
            }
            
            if (this.spawnTicks % 10 == 0 && this.spawnTicks < 70) {
                this.level().playSound(null, this.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1f, 1f);
            }
            if (this.spawnTicks == 111) {
                this.level().playSound(null, this.blockPosition(), SoundRegistry.DAWNBREAKER_EVENT, SoundSource.HOSTILE, 1f, 1f);
                AABB chunkBox = new AABB(this.blockPosition()).inflate(5);
                List<Entity> nearbyEntities = this.level().getEntities(this, chunkBox);
                for (Entity nearbyEntity : nearbyEntities) {
                    if (nearbyEntity instanceof LivingEntity closestTarget) {
                        double x = closestTarget.getX() - (this.getX());
                        double z = closestTarget.getZ() - this.getZ();
                        closestTarget.knockback(10F, -x, -z);
                        closestTarget.hurt(this.level().damageSources().mobAttack(this), 50f * BossConfig.decaying_king_damage_modifier);
                    }
                }
                if (!this.level().isClientSide) {
                    ParticleHandler.particleSphere(this.level(), 1000, this.getX(), this.getY() + 1f, this.getZ(), ParticleTypes.FLAME, 1f);
                    ParticleHandler.particleOutburstMap(this.level(), 200, this.getX(), this.getY() + .1f, this.getZ(), ParticleEvents.DAWNBREAKER_MAP, 1f);
                }
            }
            if (this.spawnTicks >= 125) {
                this.setAttackAnimation(AccursedLordAnimations.IDLE);
            }
        }
    }

    public void removePlacedLava() {
        for (BlockPos pos : this.lavaPos) {
            if (this.level().getBlockState(pos).is(Blocks.LAVA)) {
                this.level().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
        }
        this.lavaPos.clear();
    }

    public AccursedLordAnimations getAttackAnimation() {
        return AccursedLordAnimations.values()[this.entityData.get(ATTACKS)];
    }

    @Override
    public void setDeath() {
        this.setAttackAnimation(AccursedLordAnimations.DEATH);
        this.removePlacedLava();
    }

    @Override
    public String[] getBlacklistedStatusEffects() {
        return BossConfig.decaying_king_status_effect_blacklist;
    }

    @Override
    public boolean canDisableShield() {
        return BossConfig.decaying_king_disables_shields;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, this::attackAnimations));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    protected SoundEvent getAmbientSound() {
        return SoundRegistry.DEMON_BOSS_IDLE_EVENT;
    }
  
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundRegistry.DEMON_BOSS_HURT_EVENT;
    }
  
    protected SoundEvent getDeathSound() {
        return SoundRegistry.DEMON_BOSS_DEATH_EVENT;
    }

    public enum AccursedLordAnimations {
        SWORDSLAM, FIREBALLS, PULL, HEATWAVE, SPIN, WITHERBALLS, HAND_SLAM, SPAWN, DEATH, IDLE
    }
}
