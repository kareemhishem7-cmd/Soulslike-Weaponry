package net.soulsweaponry.entity.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.ai.goal.DraugrBossGoal;
import net.soulsweaponry.entity.projectile.ReturningProjectile;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.EntityRegistry;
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

import java.util.Objects;

public class DraugrBoss extends BossEntity implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    public int deathTicks;
    private int spawnTicks;
    private boolean shouldDisableShield = false;
    private String weaponDamagedById = "none";
    private static final String LAST_WEAPON_DAMAGED_BY = "last_weapon_damaged_by";
    private int projectileCount;

    public DraugrBoss(EntityType<? extends DraugrBoss> entityType, Level world) {
        super(entityType, world, BossEvent.BossBarColor.WHITE);
    }

    private static final EntityDataAccessor<Boolean> IS_SHIELDING = SynchedEntityData.defineId(DraugrBoss.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> POSTURE_BROKEN = SynchedEntityData.defineId(DraugrBoss.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> STATES = SynchedEntityData.defineId(DraugrBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> POS = SynchedEntityData.defineId(DraugrBoss.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> SAME_WEAPON_COUNT = SynchedEntityData.defineId(DraugrBoss.class, EntityDataSerializers.INT);

    private PlayState attackAnimations(AnimationState<?> event) {
        if (this.isPostureBroken()) {
            event.getController().setAnimation(RawAnimation.begin().then("posture_break", Animation.LoopType.HOLD_ON_LAST_FRAME));
        } else {
            switch (this.getState()) {
                case IDLE -> {
                    if (this.isShielding()) {
                        if (event.isMoving()) {
                            event.getController().setAnimation(RawAnimation.begin().then("block_stance", Animation.LoopType.LOOP));
                        } else {
                            event.getController().setAnimation(RawAnimation.begin().then("idle_block", Animation.LoopType.LOOP));
                        }
                    } else {
                        if (event.isMoving()) {
                            event.getController().setAnimation(RawAnimation.begin().then("walk", Animation.LoopType.LOOP));
                        } else {
                            event.getController().setAnimation(RawAnimation.begin().then("idle", Animation.LoopType.LOOP));
                        }
                    }
                }
                case SPAWN -> event.getController().setAnimation(RawAnimation.begin().then("spawn", Animation.LoopType.HOLD_ON_LAST_FRAME));
                case DEATH -> event.getController().setAnimation(RawAnimation.begin().then("death", Animation.LoopType.HOLD_ON_LAST_FRAME));
                case COUNTER -> event.getController().setAnimation(RawAnimation.begin().then("counter", Animation.LoopType.HOLD_ON_LAST_FRAME));
                case SHIELD_BASH -> event.getController().setAnimation(RawAnimation.begin().then("shield_bash", Animation.LoopType.HOLD_ON_LAST_FRAME));
                case SHIELD_VAULT -> event.getController().setAnimation(RawAnimation.begin().then("shield_vault", Animation.LoopType.HOLD_ON_LAST_FRAME));
                case SWIPES -> event.getController().setAnimation(RawAnimation.begin().then("swipes", Animation.LoopType.HOLD_ON_LAST_FRAME));
                case BACKSTEP -> event.getController().setAnimation(RawAnimation.begin().then("backstep_block", Animation.LoopType.HOLD_ON_LAST_FRAME));
                case HEAVY -> event.getController().setAnimation(RawAnimation.begin().then("charged_attack", Animation.LoopType.HOLD_ON_LAST_FRAME));
                case GROUND_SLAM -> event.getController().setAnimation(RawAnimation.begin().then("ground_slam", Animation.LoopType.HOLD_ON_LAST_FRAME));
                case PARRY -> event.getController().setAnimation(RawAnimation.begin().then("parry", Animation.LoopType.HOLD_ON_LAST_FRAME));
                case BATTLE_CRY -> event.getController().setAnimation(RawAnimation.begin().then("battle_cry", Animation.LoopType.HOLD_ON_LAST_FRAME));
                case LEAP -> event.getController().setAnimation(RawAnimation.begin().then("sword_leap", Animation.LoopType.HOLD_ON_LAST_FRAME));
                case RUN_THRUST -> event.getController().setAnimation(RawAnimation.begin().then("thrust_run", Animation.LoopType.HOLD_ON_LAST_FRAME));
            }
        }
        return PlayState.CONTINUE;
    }

    public static AttributeSupplier.Builder createBossAttributes() {
        return Monster.createMonsterAttributes()
        .add(Attributes.FOLLOW_RANGE, 60D)
        .add(Attributes.MAX_HEALTH, BossConfig.old_champions_remains_health)
        .add(Attributes.MOVEMENT_SPEED, 0.23D)
        .add(Attributes.ATTACK_DAMAGE, 10D)
        .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
        .add(Attributes.ARMOR, BossConfig.old_champions_remains_armor);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_SHIELDING, Boolean.FALSE);
        builder.define(POSTURE_BROKEN, Boolean.FALSE);
        builder.define(STATES, 0);
        builder.define(POS, BlockPos.ZERO);
        builder.define(SAME_WEAPON_COUNT, 0);
    }

    @Override
	protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new DraugrBossGoal(this));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(5, (new HurtByTargetGoal(this)).setAlertOthers());
		super.registerGoals();
	}

    public void setShielding(boolean bl) {
        this.entityData.set(IS_SHIELDING, bl);
    }

    public boolean isShielding() {
        return this.entityData.get(IS_SHIELDING);
    }

    public void setPostureBroken(boolean bl) {
        this.entityData.set(POSTURE_BROKEN, bl);
    }

    public boolean isPostureBroken() {
        return this.entityData.get(POSTURE_BROKEN);
    }

    private void setSameWeaponCount(int amount) {
        this.entityData.set(SAME_WEAPON_COUNT, amount);
    }

    private void addSameWeaponCount() {
        this.setSameWeaponCount(this.getSameWeaponCount() + 1);
    }

    private int getSameWeaponCount() {
        return this.entityData.get(SAME_WEAPON_COUNT);
    }

    public void setTargetPos(BlockPos pos) {
        this.entityData.set(POS, pos);
    }

    public BlockPos getTargetPos() {
        return this.entityData.get(POS);
    }

    public void setState(States attack) {
        for (int i = 0; i < States.values().length; i++) {
            if (States.values()[i].equals(attack)) {
                this.entityData.set(STATES, i);
            }
        }
    }

    public States getState() {
        return States.values()[this.entityData.get(STATES)];
    }

    public enum States {
        IDLE, SPAWN, DEATH, COUNTER, SHIELD_BASH, SHIELD_VAULT, SWIPES, BACKSTEP, HEAVY, GROUND_SLAM,
        PARRY, BATTLE_CRY, LEAP, RUN_THRUST
    }

    public void setSpawning() {
        this.setState(States.SPAWN);
    }

    @Override
    public boolean isSpawning() {
        return this.getState().equals(States.SPAWN);
    }

    public void aiStep() {
        super.aiStep();
        
        if (this.isSpawning()) {
            this.spawnTicks++;
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 50));
            for(int i = 0; i < 30; ++i) {
                RandomSource random = this.getRandom();
                BlockPos pos = this.blockPosition();
                double d = random.nextGaussian() * 0.05D;
                double e = random.nextGaussian() * 0.05D;
                double newX = random.nextDouble() - 0.5D + random.nextGaussian() * 0.15D + d;
                double newZ = random.nextDouble() - 0.5D + random.nextGaussian() * 0.15D + e;
                double newY = random.nextDouble() - 0.5D + random.nextDouble() * 0.5D;
                level().addParticle(ParticleTypes.SOUL, pos.getX(), pos.getY(), pos.getZ(), newX/2, newY/8, newZ/2);
                level().addParticle(ParticleTypes.LARGE_SMOKE, pos.getX(), pos.getY(), pos.getZ(), newX/2, newY/8, newZ/2);
            }
            
            if (this.spawnTicks % 10 == 0 && this.spawnTicks < 40) {
                this.level().playSound(null, this.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1f, 1f);
            }
            if (this.spawnTicks == 48 || this.spawnTicks == 55) {
                this.level().playSound(null, this.blockPosition(), SoundRegistry.SWORD_HIT_SHIELD_EVENT, SoundSource.HOSTILE, 1f, 1f);
                for (Entity entity : this.level().getEntities(this, getBoundingBox().inflate(10f))) {
                    if (entity instanceof LivingEntity) {
                        ((LivingEntity)entity).addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 0));
                        ((LivingEntity)entity).addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
                    }
                }
            }
            if (this.spawnTicks >= 70) {
                this.setState(States.IDLE);
            }
        }

        if (this.getHealth() <= this.getMaxHealth() / 2.0F) {
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 10, 0));
            this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 10, 1));
            for(int i = 0; i < 2; ++i) {
                this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D), 0.0D, 0.0D, 0.0D);
            }
        } else if (this.level().canSeeSky(this.blockPosition())) {
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 1));
            this.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 10, 1));
            for(int i = 0; i < 2; ++i) {
                this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D), 0.0D, 0.0D, 0.0D);
            }
        }
        if (this.isShielding()) this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20, 1));
    }

    /**
     * For each hit the boss takes with the same weapon, the more resistant it grows against that weapon.
     * The attacker has to switch between weapons to fully utilize their damage. When starting to become
     * resistant, the damage sound changes from ENTITY_WITHER_SKELETON_HURT to ENTITY_ZOMBIE_ATTACK_IRON_DOOR.
     * {@link net.soulsweaponry.items.TrickWeapon} come especially in handy here.
     * <p>
     * Also reflect projectiles after 3 consecutive projectile hits if not hit with melee attacks.
    */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof LivingEntity attacker) {
            String item = attacker.getMainHandItem().getDescriptionId();
            if (Objects.equals(this.weaponDamagedById, item)) {
                this.addSameWeaponCount();
            } else {
                this.setSameWeaponCount(0);
            }
            if (this.getSameWeaponCount() >= BossConfig.old_champions_remains_hits_before_growing_resistant) {
                double x = this.getSameWeaponCount() - (BossConfig.old_champions_remains_hits_before_growing_resistant -
                        this.getSameWeaponCount() > 0 ? 1 : 0);
                amount = (float) (amount * Math.pow((1f / 1.07f), x));
            }
            this.weaponDamagedById = item;
        }
        if (source.getDirectEntity() instanceof Projectile projectile) {
            if (this.projectileCount <= 0) {
                if (!this.level().isClientSide) {
                    ParticleHandler.particleSphereList(this.level(), 30, this.getX(), this.getY(0.5f), this.getZ(), 0.3f, ParticleRegistry.NIGHTFALL_PARTICLE, ParticleRegistry.BLUE_FLAME);
                }
                if (projectile instanceof ReturningProjectile) {
                    return false;
                }
                this.level().playSound(null, this.blockPosition(), SoundEvents.PHANTOM_AMBIENT, SoundSource.HOSTILE, 1f, 1f);
                if (source.getEntity() instanceof LivingEntity attacker) {
                    double speed = projectile.getDeltaMovement().length();
                    Vec3 newDir = this.position().subtract(attacker.position());
                    projectile.setDeltaMovement(
                            newDir.x * speed,
                            newDir.y * speed,
                            newDir.z * speed
                    );
                }
                return false;
            } else {
                this.projectileCount--;
            }
        } else {
            this.projectileCount = (int) BossConfig.old_champions_remains_max_projectile_hits_before_immune;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putString(LAST_WEAPON_DAMAGED_BY, this.weaponDamagedById);
    }

    @Override
    public int getXp() {
        return (int) BossConfig.old_champions_remains_xp;
    }

    @Override
    public SoundEvent getBossMusic() {
        return SoundRegistry.DRAUGR_BOSS_SONG;
    }

    @Override
    public boolean hasBossMusic() {
        return true;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains(LAST_WEAPON_DAMAGED_BY)) {
            this.weaponDamagedById = nbt.getString(LAST_WEAPON_DAMAGED_BY);
        }
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return BossConfig.old_champions_remains_has_inverted_heal_and_harm;
    }

    @Override
    public String[] getBlacklistedStatusEffects() {
        return BossConfig.old_champions_remains_status_effect_blacklist;
    }

    @Override
    public boolean fireImmune() {
        return BossConfig.old_champions_remains_is_fire_immune;
    }

    @Override
    public int getTicksUntilDeath() {
        return 20;
    }

    @Override
    public int getDeathTicks() {
        return this.deathTicks;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.setState(States.DEATH);
        CustomDeathHandler.deathExplosionEvent(this.level(), this.position(), SoundRegistry.NIGHTFALL_SPAWN_EVENT, ParticleTypes.LARGE_SMOKE, ParticleTypes.SOUL_FIRE_FLAME, ParticleRegistry.BLACK_FLAME);
        NightShade entity = new NightShade(EntityRegistry.NIGHT_SHADE, level());
        entity.setPosRaw(this.getX(), this.getY() + .1F, this.getZ());
        entity.setDeltaMovement(0, .1f, 0);
        entity.setSpawn();
        level().addFreshEntity(entity);
    }

    @Override
    public void setDeath() {
    }

    @Override
    public void tickDeath() {
        this.deathTicks++;
        if (this.deathTicks >= this.getTicksUntilDeath() && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EntityEvent.POOF);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public boolean canDisableShield() {
        return BossConfig.old_champions_remains_disables_shields && this.shouldDisableShield || BossConfig.old_champions_remains_disables_shields_all_attacks;
    }

    public void updateDisableShield(boolean bl) {
        this.shouldDisableShield = bl;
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
        return SoundEvents.WITHER_SKELETON_AMBIENT;
    }
  
    protected SoundEvent getHurtSound(DamageSource source) {
        if (this.getSameWeaponCount() >= BossConfig.old_champions_remains_hits_before_growing_resistant) {
            return SoundEvents.ZOMBIE_ATTACK_IRON_DOOR;
        } else {
            return SoundEvents.WITHER_SKELETON_HURT;
        }
    }
  
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_SKELETON_DEATH;
    }
}
