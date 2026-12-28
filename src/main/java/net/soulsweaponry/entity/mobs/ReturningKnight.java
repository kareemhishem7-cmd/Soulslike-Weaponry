package net.soulsweaponry.entity.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.ai.goal.ReturningKnightGoal;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.CustomDeathHandler;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public class ReturningKnight extends BossEntity implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private int spawnTicks;
    public int deathTicks;
    private final List<UUID> healers = new ArrayList<>();
    
    public ReturningKnight(EntityType<? extends ReturningKnight> entityType, Level world) {
        super(entityType, world, BossEvent.BossBarColor.BLUE);
    }

    private static final EntityDataAccessor<Boolean> OBLITERATE = SynchedEntityData.defineId(ReturningKnight.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BLIND = SynchedEntityData.defineId(ReturningKnight.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SUMMON = SynchedEntityData.defineId(ReturningKnight.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> RUPTURE = SynchedEntityData.defineId(ReturningKnight.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> UNBREAKABLE = SynchedEntityData.defineId(ReturningKnight.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SPAWN = SynchedEntityData.defineId(ReturningKnight.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DEATH = SynchedEntityData.defineId(ReturningKnight.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> MACE_OF_SPADES = SynchedEntityData.defineId(ReturningKnight.class, EntityDataSerializers.BOOLEAN);


    private PlayState predicate(AnimationState<?> state) {
        if (this.getDeath()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("death"));
        } else if (this.isSpawning()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("spawn"));
        } else if (this.getUnbreakable()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("unbreakable"));
        } else if (this.getSummon()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("summon_warriors"));
        } else if (this.getObliterate()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("obliterate"));
        } else if (this.getBlind()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("blinding_reflection"));
        } else if (this.getRupture()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("rupture"));
        } else if (this.getMaceOfSpades()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("mace_of_spades"));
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
        builder.define(OBLITERATE, false);
        builder.define(BLIND, false);
        builder.define(SUMMON, false);
        builder.define(RUPTURE, false);
        builder.define(UNBREAKABLE, false);
        builder.define(SPAWN, false);
        builder.define(DEATH, false);
        builder.define(MACE_OF_SPADES, false);
    }

    public static AttributeSupplier.Builder createBossAttributes() {
        return Monster.createMonsterAttributes()
        .add(Attributes.FOLLOW_RANGE, 50D)
        .add(Attributes.MAX_HEALTH, BossConfig.returning_knight_health)
        .add(Attributes.MOVEMENT_SPEED, 0.15D)
        .add(Attributes.ATTACK_DAMAGE, 15.0D)
        .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
        .add(Attributes.ARMOR, BossConfig.returning_knight_armor);
    }

    @Override
	protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ReturningKnightGoal(this));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(5, (new HurtByTargetGoal(this)).setAlertOthers());
		super.registerGoals();
	}

    @Override
    public int getTicksUntilDeath() {
        return 70;
    }

    @Override
    public int getDeathTicks() {
        return this.deathTicks;
    }

    @Override
    public void setDeath() {
        this.setDeath(true);
    }

    @Override
    public void tickDeath() {
        this.deathTicks++;
        if (this.deathTicks >= this.getTicksUntilDeath() && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EntityEvent.POOF);
            CustomDeathHandler.deathExplosionEvent(this.level(), this.position(), SoundRegistry.DAWNBREAKER_EVENT, ParticleTypes.LARGE_SMOKE, ParticleRegistry.NIGHTFALL_PARTICLE);
            this.remove(RemovalReason.KILLED);
        }
    }

    public void setObliterate(boolean bl) {
        this.entityData.set(OBLITERATE, bl);
    }

    public boolean getObliterate() {
        return this.entityData.get(OBLITERATE);
    }

    public void setBlind(boolean bl) {
        this.entityData.set(BLIND, bl);
    }

    public boolean getBlind() {
        return this.entityData.get(BLIND);
    }

    public void setSummon(boolean bl) {
        this.entityData.set(SUMMON, bl);
    }

    public boolean getSummon() {
        return this.entityData.get(SUMMON);
    }

    public void setRupture(boolean bl) {
        this.entityData.set(RUPTURE, bl);
    }

    public boolean getRupture() {
        return this.entityData.get(RUPTURE);
    }

    public void setMaceOfSpades(boolean bl) {
        this.entityData.set(MACE_OF_SPADES, bl);
    }

    public boolean getMaceOfSpades() {
        return this.entityData.get(MACE_OF_SPADES);
    }

    public void setUnbreakable(boolean bl) {
        this.entityData.set(UNBREAKABLE, bl);
    }

    public boolean getUnbreakable() {
        return this.entityData.get(UNBREAKABLE);
    }

    public void setSpawning(boolean bl) {
        this.entityData.set(SPAWN, bl);
    }

    @Override
    public boolean isSpawning() {
        return this.entityData.get(SPAWN);
    }

    public void setDeath(boolean bl) {
        this.entityData.set(DEATH, bl);
    }

    public boolean getDeath() {
        return this.entityData.get(DEATH);
    }

    @Override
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
                level().addParticle(ParticleTypes.SOUL, pos.getX(), pos.getY(), pos.getZ(), newX/2, newY/2, newZ/2);
                level().addParticle(ParticleTypes.LARGE_SMOKE, pos.getX(), pos.getY(), pos.getZ(), newX/2, newY/2, newZ/2);
            }
            
            if (this.spawnTicks % 10 == 0) {
                this.level().playSound(null, this.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1f, 1f);
            }
            if (this.spawnTicks >= 80) {
                this.setSpawning(false);
            }
        }

        //Unbreakable particles
        if (this.getHealth() <= this.getMaxHealth() / 2.0F && !this.getDeath()) {
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 10, 0));
            this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 10, this.getAttackingPlayers().size() >= 3 ? 3 : 2));

            double d = this.random.nextGaussian() * 0.05D;
            double e = this.random.nextGaussian() * 0.05D;
            for(int i = 0; i < 2; ++i) {
                double newX = this.random.nextDouble() - 0.5D + this.random.nextGaussian() * 0.15D + d;
                double newZ = this.random.nextDouble() - 0.5D + this.random.nextGaussian() * 0.15D + e;
                double newY = this.random.nextDouble() - 0.5D + this.random.nextDouble() * 0.5D;
                this.level().addParticle(ParticleTypes.WAX_OFF, this.getX(), this.getY() + 5.5f, this.getZ(), newX*25, newY*18, newZ*25);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
           return false;
        } else {
            Entity entity = source.getDirectEntity();
            if (entity instanceof Projectile projectile && !this.isProjectileWhitelisted(projectile)) {
                return false;
            }
            return super.hurt(source, amount);
        }
    }

    @Override
    public String[] getWhitelistedProjectiles() {
        return BossConfig.returning_knight_projectile_immunity_whitelist;
    }

    @Override
    public String[] getBlacklistedStatusEffects() {
        return BossConfig.returning_knight_status_effect_blacklist;
    }

    @Override
    public boolean canDisableShield() {
        return BossConfig.returning_knight_disables_shields;
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return BossConfig.returning_knight_has_inverted_heal_and_harm;
    }

    @Override
    public boolean fireImmune() {
        return BossConfig.returning_knight_is_fire_immune;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    @Override
    public int getXp() {
        return (int) BossConfig.returning_knight_xp;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        //Reflect all projectiles
        //Box chunkBox = new Box(this.getX() - 4, this.getEyeY() - 2, this.getZ() - 4, this.getX() + 4, this.getEyeY() + 2, this.getZ() + 4);
        AABB chunkBox = this.getBoundingBox().inflate(3);
        List<Entity> nearbyEntities = this.level().getEntities(this, chunkBox);
        for (Entity entity : nearbyEntities) {
            if (entity instanceof AbstractArrow projectile && !this.isProjectileWhitelisted(projectile)) {
                projectile.setDeltaMovement(-projectile.getDeltaMovement().x(), -projectile.getDeltaMovement().y(), -projectile.getDeltaMovement().z());
            }
        }
        this.breakSurroundingBlocks();
    }

    public boolean hasHealersAlive() {
        if (this.level() instanceof ServerLevel serverWorld) {
            // Use iterator for safely removing of the uuids of entities that don't exist anymore
            Iterator<UUID> iterator = this.healers.iterator();
            while (iterator.hasNext()) {
                UUID uuid = iterator.next();
                Entity entity = serverWorld.getEntity(uuid);
                if (entity == null || !entity.isAlive()) {
                    iterator.remove();
                }
            }
            return !this.healers.isEmpty();
        }
        return false;
    }

    public void addHealer(UUID uuid) {
        this.healers.add(uuid);
    }

    @Override
    public SoundEvent getBossMusic() {
        return null;
    }

    @Override
    public boolean hasBossMusic() {
        return false;
    }

    protected SoundEvent getAmbientSound() {
        return SoundRegistry.DEATH_SCREAMS_EVENT;
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundRegistry.KNIGHT_HIT_EVENT;
    }

    protected SoundEvent getDeathSound() {
        return SoundRegistry.KNIGHT_DEATH_EVENT;
    }
}
