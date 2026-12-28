package net.soulsweaponry.entity.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.ai.goal.ChaosMonarchGoal;
import net.soulsweaponry.items.abilities.inventorytick.CorruptGround;
import net.soulsweaponry.registry.*;
import net.soulsweaponry.util.CustomDeathHandler;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.util.GeckoLibUtil;

import java.util.List;

public class ChaosMonarch extends BossEntity implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    public int deathTicks;
    private int spawnTicks;
    private static final EntityDataAccessor<Integer> ATTACK = SynchedEntityData.defineId(ChaosMonarch.class, EntityDataSerializers.INT);
    public static final CorruptGround CORRUPT_GROUND = new CorruptGround(
            (int) BossConfig.chaos_monarch_wither_ground_range,
            0, 3, 0,
            List.of(new MobEffectInstance(MobEffects.WITHER, 80, 1))
    );

    public ChaosMonarch(EntityType<? extends BossEntity> entityType, Level world) {
        super(entityType, world, BossBarColor.PURPLE);
    }

    private PlayState predicate(AnimationState<?> state) {
        switch (this.getAttack()) {
            case SPAWN -> state.getController().setAnimation(RawAnimation.begin().thenPlay("spawn"));
            case TELEPORT -> state.getController().setAnimation(RawAnimation.begin().thenPlay("teleport"));
            case MELEE -> state.getController().setAnimation(RawAnimation.begin().thenPlay("swing_staff"));
            case LIGHTNING -> state.getController().setAnimation(RawAnimation.begin().thenPlay("lightning_call"));
            case SHOOT -> state.getController().setAnimation(RawAnimation.begin().thenPlay("shoot"));
            case BARRAGE -> state.getController().setAnimation(RawAnimation.begin().thenPlay("barrage"));
            case DEATH -> state.getController().setAnimation(RawAnimation.begin().thenPlay("death"));
            default -> state.getController().setAnimation(RawAnimation.begin().thenPlay("idle"));
        }
        return PlayState.CONTINUE;
    }

    @Override
	protected void registerGoals() {
        this.goalSelector.addGoal(1, new ChaosMonarchGoal(this));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, AccursedLordBoss.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(5, (new HurtByTargetGoal(this)).setAlertOthers());
		super.registerGoals();
	}

    public static AttributeSupplier.Builder createBossAttributes() {
        return Monster.createMonsterAttributes()
        .add(Attributes.FOLLOW_RANGE, 60D)
        .add(Attributes.MAX_HEALTH, BossConfig.chaos_monarch_health)
        .add(Attributes.MOVEMENT_SPEED, 0.15D)
        .add(Attributes.ATTACK_DAMAGE, 20.0D)
        .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
        .add(Attributes.ARMOR, BossConfig.chaos_monarch_armor)
        .add(Attributes.ATTACK_KNOCKBACK, 2.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTACK, 0);
    }

    @Override
    public int getTicksUntilDeath() {
        return 80;
    }

    @Override
    public int getDeathTicks() {
        return this.deathTicks;
    }

    @Override
    public void setDeath() {
        this.setAttack(7);
    }

    @Override
    public void tickDeath() {
        this.deathTicks++;
        if (this.deathTicks >= this.getTicksUntilDeath() && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EntityEvent.POOF);
            CustomDeathHandler.deathExplosionEvent(this.level(), this.position(), SoundRegistry.DAWNBREAKER_EVENT, ParticleTypes.LARGE_SMOKE, ParticleTypes.DRAGON_BREATH, ParticleRegistry.PURPLE_FLAME);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.isSpawning()) {
            this.spawnTicks++;
            ParticleOptions[] dragonParticles = {ParticleTypes.DRAGON_BREATH, ParticleTypes.DRAGON_BREATH};
            ParticleOptions[] portalParticles = {ParticleTypes.PORTAL};
            if (this.spawnTicks % 2 == 0 && this.spawnTicks < 20) {
                this.particleExplosion(portalParticles, 4f);
            }
            if (this.spawnTicks == 40) {
                this.particleExplosion(dragonParticles, .5f);
                this.level().playSound(null, this.blockPosition(), SoundEvents.WITHER_DEATH, SoundSource.HOSTILE, 1f, 1f);
            }
            if (this.spawnTicks >= 60) {
                this.setAttack(0);;
            }
        }
    }

    /* static enum Test {
        ATTACK,
        SHOOT,
        IDLE,
        DEATH
    }
    public static final Test TESTING[] = Test.values();
    System.out.println(TESTING[MathHelper.floor(this.getHeadYaw() / 90.0 + 0.5) & 3]); */
    /* & <-- verifies both operands
    && <-- stops evaluating if the first operand evaluates to false since the result will be false */

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source == (this.level().damageSources().lightningBolt())) {
            return false;
        }
        if (source.is(DamageTypes.WITHER)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public int getXp() {
        return (int) BossConfig.chaos_monarch_xp;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.hasEffect(EffectRegistry.DECAY) && this.tickCount % 10 == 0) {
            this.heal(this.getEffect(EffectRegistry.DECAY).getAmplifier() + 1 + this.getAttackingPlayers().size());
            for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3D))) {
                if (!(target instanceof Player) && target != this) {
                    target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 3));
                }
            }
        }
        if (BossConfig.chaos_monarch_wither_ground) {
            this.turnBlocks(this.level(), this.blockPosition());
        }
    }

    @Override
    public boolean isSpawning() {
        return this.getAttack() == Attack.SPAWN;
    }

    @Override
    public SoundEvent getBossMusic() {
        return null;
    }

    @Override
    public boolean hasBossMusic() {
        return false;
    }

    private void turnBlocks(Level world, BlockPos blockPos) {
        CORRUPT_GROUND.turnBlocks(this, world, blockPos, ArmorRegistry.CHAOS_ROBES.getDefaultInstance());
    }

    private void particleExplosion(ParticleOptions[] particles, float sizeModifier) {
        this.roundParticleOutburst(this.level(), 1000, particles, this.getX(), this.getY() + 3, this.getZ(), sizeModifier);
    }

    public void roundParticleOutburst(Level world, double points, ParticleOptions[] particles, double x, double y, double z, float sizeModifier) {
        double phi = Math.PI * (3. - Math.sqrt(5.));
        for (int i = 0; i < points; i++) {
            double velocityY = 1 - (i/(points - 1)) * 2;
            double radius = Math.sqrt(1 - velocityY*velocityY);
            double theta = phi * i;
            double velocityX = Math.cos(theta) * radius;
            double velocityZ = Math.sin(theta) * radius;
            for (ParticleOptions particle : particles) {
                world.addParticle(particle, true, x, y, z, velocityX * sizeModifier, velocityY * sizeModifier, velocityZ * sizeModifier);
            }
        } 
    }

    /**
     * Set the attack based on integer as Attack Id
     * <p>Idle: > 1 || 7 <
     * <p>Spawn: 1
     * <p>Teleport: 2
     * <p>Melee: 3
     * <p>Lightning: 4
     * <p>Shoot: 5
     * <p>Barrage 6
     * <p>Death: 7
     */
    public void setAttack(int attackId) {
        this.entityData.set(ATTACK, attackId);
    }

    /**
     * Turns the given integer previously to the datatracker into an enum for switch
     * statements.
     * 
     * <p> Was previously:
     * public int getAttack() {
     *      return this.dataTracker.get(ATTACK);
     * }
     * <p> Was changed to current function for clarity reasons.
     */
    
    public Attack getAttack() {
        return Attack.values()[this.entityData.get(ATTACK)];
    }

    public enum Attack {
        IDLE, SPAWN, TELEPORT, MELEE, LIGHTNING, SHOOT, BARRAGE, DEATH
    }

    public Vec3 getRotationVec(float pitch, float yaw) {
        float f = pitch * ((float)Math.PI / 180);
        float g = -yaw * ((float)Math.PI / 180);
        float h = Mth.cos(g);
        float i = Mth.sin(g);
        float j = Mth.cos(f);
        float k = Mth.sin(f);
        return new Vec3(i * j, -k, h * j);
    }
    
    @Override
    public boolean canDisableShield() {
        return BossConfig.chaos_monarch_disables_shields;
    }

    @Override
    public boolean fireImmune() {
        return BossConfig.chaos_monarch_is_fire_immune;
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return BossConfig.chaos_monarch_has_inverted_heal_and_harm;
    }

    @Override
    public String[] getBlacklistedStatusEffects() {
        return BossConfig.chaos_monarch_status_effect_blacklist;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }
}
