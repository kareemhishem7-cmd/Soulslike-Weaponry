package net.soulsweaponry.entity.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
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
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.ai.goal.DayStalkerGoal;
import net.soulsweaponry.entity.projectile.noclip.AirCombustion;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.CustomDeathHandler;
import net.soulsweaponry.particles.ParticleHandler;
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

public class DayStalker extends BossEntity implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    public int deathTicks;
    public int phaseTwoTicks;
    public int spawnTicks;
    public int phaseTwoMaxTransitionTicks = 120;
    public int maxSpawnTicks = 50;
    public int flightTimer = 0;
    public static final int ATTACKS_LENGTH = DayStalker.Attacks.values().length;
    private static final EntityDataAccessor<Integer> ATTACKS = SynchedEntityData.defineId(DayStalker.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> INITIATING_PHASE_2 = SynchedEntityData.defineId(DayStalker.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_PHASE_2 = SynchedEntityData.defineId(DayStalker.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_FLYING = SynchedEntityData.defineId(DayStalker.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<UUID>> PARTNER_UUID = SynchedEntityData.defineId(DayStalker.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> REMAINING_ANI_TICKS = SynchedEntityData.defineId(DayStalker.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> TARGET_POS = SynchedEntityData.defineId(DayStalker.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Boolean> CHASE_TARGET = SynchedEntityData.defineId(DayStalker.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> WAIT_ANIMATION = SynchedEntityData.defineId(DayStalker.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SPAWN_PARTICLES_STATE = SynchedEntityData.defineId(DayStalker.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> FLAMETHROWER_TARGET = SynchedEntityData.defineId(DayStalker.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Float> FLAMES_EDGE_RADIUS = SynchedEntityData.defineId(DayStalker.class, EntityDataSerializers.FLOAT);

    public DayStalker(EntityType<? extends DayStalker> entityType, Level world) {
        super(entityType, world, BossBarColor.YELLOW);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new DayStalkerGoal(this, 0.75D, true));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true, entity -> !this.isPartner(entity)));
        this.targetSelector.addGoal(5, (new HurtByTargetGoal(this)).setAlertOthers());
    }

    public void setAttackAnimation(Attacks attack) {
        for (int i = 0; i < ATTACKS_LENGTH; i++) {
            if (Attacks.values()[i].equals(attack)) {
                this.entityData.set(ATTACKS, i);
            }
        }
    }

    public Attacks getAttackAnimation() {
        return Attacks.values()[this.entityData.get(ATTACKS)];
    }

    public boolean isInitiatingPhaseTwo() {
        return this.entityData.get(INITIATING_PHASE_2);
    }

    public void setInitiatePhaseTwo(boolean bl) {
        this.entityData.set(INITIATING_PHASE_2, bl);
    }

    private PlayState chains(AnimationState<?> state) {
        if (!this.isInitiatingPhaseTwo() && this.isPhaseTwo()) {
            if (this.getAttackAnimation().equals(Attacks.FLAMES_REACH)) {
                return PlayState.STOP;
            } else {
                state.getController().setAnimation(RawAnimation.begin().then("idle_chains_2", Animation.LoopType.LOOP));
            }
        }
        return PlayState.CONTINUE;
    }

    private PlayState idles(AnimationState<?> state) {
        if (this.isDeadOrDying() || this.getAttackAnimation().equals(Attacks.DEATH) || this.getDeathTicks() > 0) {
            if (this.isPhaseTwo()) {
                state.getController().setAnimation(RawAnimation.begin().then("death_2", Animation.LoopType.LOOP));
            } else {
                state.getController().setAnimation(RawAnimation.begin().then("death_1", Animation.LoopType.LOOP));
            }
        } else {
            if (!this.isInitiatingPhaseTwo()) {
                if (this.isPhaseTwo()) {
                    if (!this.getAttackAnimation().equals(Attacks.FLAMES_REACH)) {
                        state.getController().setAnimation(RawAnimation.begin().then("idle_2", Animation.LoopType.LOOP));
                    } else {
                        state.getController().setAnimation(RawAnimation.begin().then("idle_flames_reach_2", Animation.LoopType.LOOP));
                    }
                } else {
                    if (!this.getAttackAnimation().equals(Attacks.FLAMES_REACH)) {
                        if (this.isFlying()) {
                            state.getController().setAnimation(RawAnimation.begin().then("idle_flying_1", Animation.LoopType.LOOP));
                        } else {
                            state.getController().setAnimation(RawAnimation.begin().then("idle_1", Animation.LoopType.LOOP));
                        }
                    } else {
                        state.getController().setAnimation(RawAnimation.begin().then("idle_flames_reach_1", Animation.LoopType.LOOP));
                    }
                }
            }
        }
        return PlayState.CONTINUE;
    }

    private PlayState attacks(AnimationState<?> state) {
        if (this.isDeadOrDying()) return PlayState.STOP;
        if (this.isInitiatingPhaseTwo()) {
            state.getController().setAnimation(RawAnimation.begin().then("start_phase_2", Animation.LoopType.PLAY_ONCE));
        } else if (this.isSpawning()) {
            state.getController().setAnimation(RawAnimation.begin().then("spawn_1", Animation.LoopType.PLAY_ONCE));
        } else {
            if (!this.isPhaseTwo()) {
                switch (this.getAttackAnimation()) {
                    case AIR_COMBUSTION -> state.getController().setAnimation(RawAnimation.begin().then("air_combustion_1", Animation.LoopType.LOOP));
                    case DECIMATE -> state.getController().setAnimation(RawAnimation.begin().then("decimate_1", Animation.LoopType.LOOP));
                    case DAWNBREAKER -> state.getController().setAnimation(RawAnimation.begin().then("dawnbreaker_1", Animation.LoopType.LOOP));
                    case CHAOS_STORM -> state.getController().setAnimation(RawAnimation.begin().then("chaos_storm_1", Animation.LoopType.LOOP));
                    case FLAMETHROWER -> state.getController().setAnimation(RawAnimation.begin().then("flamethrower_1", Animation.LoopType.LOOP));
                    case SUNFIRE_RUSH -> state.getController().setAnimation(RawAnimation.begin().then("sunfire_rush_1", Animation.LoopType.LOOP));
                    case CONFLAGRATION -> state.getController().setAnimation(RawAnimation.begin().then("conflagration_1", Animation.LoopType.LOOP));
                    case FLAMES_EDGE -> state.getController().setAnimation(RawAnimation.begin().then("flames_edge_1", Animation.LoopType.LOOP));
                    case FLAMES_REACH -> state.getController().setAnimation(RawAnimation.begin().then("flames_reach_1", Animation.LoopType.LOOP));
                    default -> state.getController().setAnimation(RawAnimation.begin().then("empty_1", Animation.LoopType.LOOP));
                }
            } else {
                switch (this.getAttackAnimation()) {
                    case AIR_COMBUSTION -> state.getController().setAnimation(RawAnimation.begin().then("air_combustion_2", Animation.LoopType.LOOP));
                    case DECIMATE -> state.getController().setAnimation(RawAnimation.begin().then("decimate_2", Animation.LoopType.LOOP));
                    case DAWNBREAKER -> state.getController().setAnimation(RawAnimation.begin().then("dawnbreaker_2", Animation.LoopType.LOOP));
                    case CHAOS_STORM -> state.getController().setAnimation(RawAnimation.begin().then("chaos_storm_2", Animation.LoopType.LOOP));
                    case FLAMETHROWER -> state.getController().setAnimation(RawAnimation.begin().then("flamethrower_2", Animation.LoopType.LOOP));
                    case SUNFIRE_RUSH -> state.getController().setAnimation(RawAnimation.begin().then("sunfire_rush_2", Animation.LoopType.LOOP));
                    case CONFLAGRATION -> state.getController().setAnimation(RawAnimation.begin().then("conflagration_2", Animation.LoopType.LOOP));
                    case FLAMES_EDGE -> state.getController().setAnimation(RawAnimation.begin().then("flames_edge_2", Animation.LoopType.LOOP));
                    case RADIANCE -> state.getController().setAnimation(RawAnimation.begin().then("radiance_2", Animation.LoopType.LOOP));
                    case WARMTH -> state.getController().setAnimation(RawAnimation.begin().then("warmth_2", Animation.LoopType.LOOP));
                    case OVERHEAT -> state.getController().setAnimation(RawAnimation.begin().then("overheat_2", Animation.LoopType.LOOP));
                    case INFERNO -> state.getController().setAnimation(RawAnimation.begin().then("inferno_2", Animation.LoopType.LOOP));
                    case FLAMES_REACH -> state.getController().setAnimation(RawAnimation.begin().then("flames_reach_2", Animation.LoopType.LOOP));
                    case SKY_HIGH -> state.getController().setAnimation(RawAnimation.begin().then("sky_high_2", Animation.LoopType.LOOP));
                    default -> state.getController().setAnimation(RawAnimation.begin().then("empty_2", Animation.LoopType.LOOP));
                }
            }
        }
        return PlayState.CONTINUE;
    }
    
    @Override
    public void tickDeath() {
        this.deathTicks++;
        if (this.deathTicks == this.getTicksUntilDeath() && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EntityEvent.POOF);
            CustomDeathHandler.deathExplosionEvent(this.level(), this.position(), SoundRegistry.DAWNBREAKER_EVENT, ParticleTypes.FLAME, ParticleTypes.LARGE_SMOKE);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isPhaseTwo() ? SoundRegistry.HARD_BOSS_DEATH_LONG : SoundRegistry.HARD_BOSS_DEATH_SHORT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PHANTOM_HURT;
    }

    @Override
    public int getTicksUntilDeath() {
        return this.isPhaseTwo() ? 140 : 80;
    }

    @Override
    public int getDeathTicks() {
        return this.deathTicks;
    }

    @Override
    public void setDeath() {
        this.setAttackAnimation(Attacks.DEATH);
    }

    @Override
    public boolean fireImmune() {
        return BossConfig.day_stalker_is_fire_immune;
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return BossConfig.day_stalker_has_inverted_heal_and_harm;
    }

    @Override
    public String[] getBlacklistedStatusEffects() {
        return BossConfig.day_stalker_status_effect_blacklist;
    }

    @Override
    public boolean canDisableShield() {
        return BossConfig.day_stalker_disables_shields;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "idles", 0, this::idles));
        controllers.add(new AnimationController<>(this, "attacks", 0, this::attacks));
        controllers.add(new AnimationController<>(this, "chains", 0, this::chains));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTACKS, 0);
        builder.define(INITIATING_PHASE_2, false);
        builder.define(IS_PHASE_2, false);
        builder.define(PARTNER_UUID, Optional.empty());
        builder.define(REMAINING_ANI_TICKS, 0);
        builder.define(IS_FLYING, false);
        builder.define(TARGET_POS, BlockPos.ZERO);
        builder.define(CHASE_TARGET, true);
        builder.define(WAIT_ANIMATION, false);
        builder.define(SPAWN_PARTICLES_STATE, 0);
        builder.define(FLAMETHROWER_TARGET, BlockPos.ZERO);
        builder.define(FLAMES_EDGE_RADIUS, 2f);
    }

    @Nullable
    public NightProwler getPartner(ServerLevel world) {
        return (NightProwler) world.getEntity(this.getPartnerUuid());
    }

    public UUID getPartnerUuid() {
        return this.entityData.get(PARTNER_UUID).orElse(null);
    }

    public void setPartnerUuid(@Nullable UUID uuid) {
        this.entityData.set(PARTNER_UUID, Optional.ofNullable(uuid));
    }

    public boolean isPartner(LivingEntity living) {
        return this.getPartnerUuid() != null && living.getUUID() != null && this.getPartnerUuid().equals(living.getUUID());
    }

    public enum Attacks {
        IDLE, DEATH, SPAWN, AIR_COMBUSTION, DECIMATE, DAWNBREAKER, CHAOS_STORM, FLAMETHROWER, SUNFIRE_RUSH,
        CONFLAGRATION, FLAMES_EDGE, RADIANCE, WARMTH, OVERHEAT, INFERNO, FLAMES_REACH, BLAZE_BARRAGE, SKY_HIGH
    }

    public static AttributeSupplier.Builder createBossAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 120D)
                .add(Attributes.MAX_HEALTH, BossConfig.day_stalker_health)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 20.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 10.0D)
                .add(Attributes.ARMOR, BossConfig.day_stalker_armor)
                .add(Attributes.FLYING_SPEED, 0.8D);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        if (this.getPartnerUuid() != null) {
            nbt.putUUID("partner_uuid", this.getPartnerUuid());
        }
        nbt.putBoolean("phase_two", this.isPhaseTwo());
        nbt.putInt("remaining_ani_ticks", this.getRemainingAniTicks());
        nbt.putBoolean("is_flying", this.isFlying());
        nbt.putBoolean("chase_target", this.shouldChaseTarget());
        nbt.putInt("flight_timer", this.flightTimer);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        UUID uUID = null;
        if (nbt.hasUUID("partner_uuid")) {
            uUID = nbt.getUUID("partner_uuid");
        }
        if (uUID != null) {
            try {
                this.setPartnerUuid(uUID);
            } catch (Throwable ignored) {}
        }
        if (nbt.contains("phase_two")) {
            this.setPhaseTwo(nbt.getBoolean("phase_two"));
        }
        if (nbt.contains("remaining_ani_ticks")) {
            this.setRemainingAniTicks(nbt.getInt("remaining_ani_ticks"));
        }
        if (nbt.contains("is_flying")) {
            this.setFlying(nbt.getBoolean("is_flying"));
        }
        if (nbt.contains("chase_target")) {
            this.setChaseTarget(nbt.getBoolean("chase_target"));
        }
        if (nbt.contains("flight_timer")) {
            this.flightTimer = nbt.getInt("flight_timer");
        }
    }

    public boolean isEmpowered() {
        return (!this.level().isClientSide && this.level().isDay()) || this.isPhaseTwo();
    }

    @Override
    public int getXp() {
        return (int) BossConfig.day_stalker_xp;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!this.level().isClientSide) {
            LivingEntity partner = this.getPartner((ServerLevel) this.level());
            if (!this.isPhaseTwo() && (partner == null || partner.isDeadOrDying())) {
                this.removeAllEffects();
                this.setInitiatePhaseTwo(true);
                this.setFlying(false);
            }
        }
        if (this.isEmpowered()) {
            this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 1, false, false));
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 1, false, false));
        }
        if (this.isInitiatingPhaseTwo()) {
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 30));
            this.phaseTwoTicks++;
            this.setFlying(false);
            int maxHealTicks = this.phaseTwoMaxTransitionTicks - 40;
            float healPerTick = this.getMaxHealth() / maxHealTicks;
            this.heal(healPerTick);
            if (this.phaseTwoTicks == 76) {
                this.level().playSound(null, this.blockPosition(), SoundRegistry.DAY_STALKER_RADIANCE, SoundSource.HOSTILE, 1f, 1f);
            }
            if (this.phaseTwoTicks == 81) {
                if (!level().isClientSide) {
                    ParticleHandler.particleSphereList(this.level(), 1000, this.getX(), this.getY(), this.getZ(), 1f, ParticleTypes.FLAME, ParticleTypes.LARGE_SMOKE);
                }
                DayStalkerGoal placeHolder = new DayStalkerGoal(this, 1D, true);
                placeHolder.aoe(4D, 50f, 4f);
            }
            if (this.phaseTwoTicks >= phaseTwoMaxTransitionTicks) {
                this.setPhaseTwo(true);
                this.setInitiatePhaseTwo(false);
            }
        }
        if (this.isSpawning()) {
            this.spawnTicks++;
            if (this.spawnTicks >= this.maxSpawnTicks) {
                this.setAttackAnimation(Attacks.IDLE);
                NightProwler partner;
                if (!this.level().isClientSide && (partner = this.getPartner((ServerLevel) this.level())) != null) {
                    boolean bl = this.getRandom().nextBoolean();
                    this.setFlying(bl);
                    partner.setFlying(!bl);
                }
            }
        }
        this.setRemainingAniTicks(Math.max(this.getRemainingAniTicks() - 1, 0));
        if (this.getRemainingAniTicks() <= 0 && this.shouldWaitAnimation()) {
            this.setWaitAnimation(false);
            this.setAttackAnimation(Attacks.IDLE);
        }
    }

    @Override
    public boolean isSpawning() {
        return this.getAttackAnimation().equals(Attacks.SPAWN);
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
    public void aiStep() {
        super.aiStep();
        if (this.getParticleState() == 1 && this.level().isClientSide) {
            Vec3 pos = this.getFlamethrowerTarget().getCenter();
            double e = pos.x() - (this.getX());
            double f = pos.y() + 1D - this.getY(1.0D);
            double g = pos.z() - this.getZ();
            double distance = this.distanceToSqr(pos);
            double h = Math.sqrt(Math.sqrt(distance)) * 0.5D;
            for (int i = 0; i < 50; i++) {
                double velX = e + this.getRandom().nextGaussian()/2 * h;
                double velY = f + this.getRandom().nextGaussian()/2 * h;
                double velZ = g + this.getRandom().nextGaussian()/2 * h;
                this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getEyeY(), this.getZ(), velX / 10, velY / 10, velZ / 10);
            }
        }
        if (this.getAttackAnimation().equals(Attacks.FLAMES_EDGE)) {
            float r = this.getFlamesEdgeRadius();
            for (int theta = 0; theta < 360; theta += this.isPhaseTwo() ? 4 : 8) {
                double x0 = this.getX();
                double z0 = this.getZ();
                double x = x0 + r * Math.cos(theta * Math.PI / 180);
                double z = z0 + r * Math.sin(theta * Math.PI / 180);
                if (this.getParticleState() == 2 && this.tickCount % 8 == 0) {
                    this.level().addParticle(ParticleTypes.FLAME, x, this.getY(0.5D), z, 0, 0, 0);
                } else if (this.getParticleState() == 3) {
                    this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, this.getY(0.5D), z,
                            this.random.nextGaussian()/8, this.random.nextGaussian()/8, this.random.nextGaussian()/8);
                    this.level().addParticle(ParticleTypes.LARGE_SMOKE, x, this.getY(0.5D), z,
                            0, 0.2f, 0);
                }
            }
        }
    }

    /**
     * Sets particle state. 0 is idle or false, 1 is FLAMETHROWER, 2 is FLAMES_EDGE
     * @param type Set the particle state
     */
    public void setParticleState(int type) {
        this.entityData.set(SPAWN_PARTICLES_STATE, type);
    }

    public int getParticleState() {
        return this.entityData.get(SPAWN_PARTICLES_STATE);
    }

    public void setFlamethrowerTarget(BlockPos pos) {
        this.entityData.set(FLAMETHROWER_TARGET, pos);
    }

    public BlockPos getFlamethrowerTarget() {
        return this.entityData.get(FLAMETHROWER_TARGET);
    }

    public void setRemainingAniTicks(int ticks) {
        this.entityData.set(REMAINING_ANI_TICKS, ticks);
    }

    public int getRemainingAniTicks() {
        return this.entityData.get(REMAINING_ANI_TICKS);
    }

    public void setPhaseTwo(boolean bl) {
        this.entityData.set(IS_PHASE_2, bl);
    }

    public boolean isPhaseTwo() {
        return this.entityData.get(IS_PHASE_2);
    }

    public void setFlying(boolean bl) {
        this.entityData.set(IS_FLYING, bl);
    }

    public boolean isFlying() {
        return this.entityData.get(IS_FLYING);
    }

    public void setTargetPos(BlockPos pos) {
        this.entityData.set(TARGET_POS, pos);
    }

    public BlockPos getTargetPos() {
        return this.entityData.get(TARGET_POS);
    }

    public void setChaseTarget(boolean bl) {
        this.entityData.set(CHASE_TARGET, bl);
    }

    public boolean shouldChaseTarget() {
        return this.entityData.get(CHASE_TARGET);
    }

    public void setWaitAnimation(boolean bl) {
        this.entityData.set(WAIT_ANIMATION, bl);
    }

    public boolean shouldWaitAnimation() {
        return this.entityData.get(WAIT_ANIMATION);
    }

    public void setFlamesEdgeRadius(float radius) {
        this.entityData.set(FLAMES_EDGE_RADIUS, radius);
    }

    public float getFlamesEdgeRadius() {
        return this.entityData.get(FLAMES_EDGE_RADIUS);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInitiatingPhaseTwo()) {
            return false;
        }
        if (source.is(DamageTypes.FALL)) {
            return false;
        }
        if (this.getAttackAnimation().equals(Attacks.OVERHEAT)) {
            amount = amount * 0.6f;
        }
        if (this.isEmpowered() && source.is(DamageTypeTags.IS_PROJECTILE) && !this.isFlying()) {
            amount = amount * (this.isPhaseTwo() ? BossConfig.day_stalker_empowered_projectile_damage_taken_modifier_phase_2 :
                    BossConfig.day_stalker_empowered_projectile_damage_taken_modifier_phase_1);
            if (source.getEntity() instanceof LivingEntity attacker && this.getHealth() < this.getMaxHealth() * BossConfig.day_stalker_projectile_cause_air_combustion_below_percent_health) {
                AirCombustion airCombustion = new AirCombustion(this.level(), this, 35f * BossConfig.day_stalker_damage_modifier, this.isPhaseTwo() ? 5f : 3f, 12);
                airCombustion.setPosRaw(attacker.getX(), attacker.getY(), attacker.getZ());
                airCombustion.setEmpowered(this.isEmpowered());
                this.level().addFreshEntity(airCombustion);
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean isNoGravity() {
        return this.isFlying();
    }

    @Override
    protected void checkFallDamage(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
        if (!this.isFlying()) {
            super.checkFallDamage(heightDifference, onGround, state, landedPosition);
        }
    }

    @Override
    public boolean onClimbable() {
        return !this.isFlying() && super.onClimbable();
    }

    @Override
    protected boolean shouldDropLoot() {
        return this.isPhaseTwo();
    }
}
