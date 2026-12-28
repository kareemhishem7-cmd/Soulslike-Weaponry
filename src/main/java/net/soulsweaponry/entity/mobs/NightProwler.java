package net.soulsweaponry.entity.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.ai.goal.NightProwlerGoal;
import net.soulsweaponry.registry.*;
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

public class NightProwler extends BossEntity implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private int openPortalTicks;
    public int deathTicks;
    public int phaseTwoTicks;
    public int spawnTicks;
    public int phaseTwoMaxTransitionTicks = 120;
    public int maxSpawnTicks = 50;
    private int[] aliveSummons = new int[0];
    public static final int ATTACKS_LENGTH = Attacks.values().length;
    private static final EntityDataAccessor<Integer> ATTACKS = SynchedEntityData.defineId(NightProwler.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> INITIATING_PHASE_2 = SynchedEntityData.defineId(NightProwler.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_PHASE_2 = SynchedEntityData.defineId(NightProwler.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_FLYING = SynchedEntityData.defineId(NightProwler.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<UUID>> PARTNER_UUID = SynchedEntityData.defineId(NightProwler.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> REMAINING_ANI_TICKS = SynchedEntityData.defineId(NightProwler.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> TARGET_POS = SynchedEntityData.defineId(NightProwler.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Boolean> CHASE_TARGET = SynchedEntityData.defineId(NightProwler.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> WAIT_ANIMATION = SynchedEntityData.defineId(NightProwler.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SPAWN_PARTICLES_STATE = SynchedEntityData.defineId(NightProwler.class, EntityDataSerializers.INT);

    public NightProwler(EntityType<? extends NightProwler> entityType, Level world) {
        super(entityType, world, BossBarColor.PURPLE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new NightProwlerGoal(this, 0.75D, true));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true, entity -> !this.isPartner(entity)));
        this.targetSelector.addGoal(5, (new HurtByTargetGoal(this)).setAlertOthers());
    }

    public void setAttackAnimation(NightProwler.Attacks attack) {
        for (int i = 0; i < ATTACKS_LENGTH; i++) {
            if (NightProwler.Attacks.values()[i].equals(attack)) {
                this.entityData.set(ATTACKS, i);
            }
        }
    }

    public NightProwler.Attacks getAttackAnimation() {
        return NightProwler.Attacks.values()[this.entityData.get(ATTACKS)];
    }

    public boolean isInitiatingPhaseTwo() {
        return this.entityData.get(INITIATING_PHASE_2);
    }

    public void setInitiatePhaseTwo(boolean bl) {
        this.entityData.set(INITIATING_PHASE_2, bl);
    }

    private PlayState attacks(AnimationState<?> state) {
        if (this.isDeadOrDying()) return PlayState.STOP;
        if (this.isInitiatingPhaseTwo()) {
            state.getController().setAnimation(RawAnimation.begin().then("start_phase_2", Animation.LoopType.PLAY_ONCE));
            return PlayState.CONTINUE;
        } else if (this.isSpawning()) {
            state.getController().setAnimation(RawAnimation.begin().then("spawn_1", Animation.LoopType.PLAY_ONCE));
        } else {
            if (!this.isPhaseTwo()) {
                switch (this.getAttackAnimation()) {
                    case TRINITY -> state.getController().setAnimation(RawAnimation.begin().then("trinity_1", Animation.LoopType.LOOP));
                    case REAPING_SLASH -> state.getController().setAnimation(RawAnimation.begin().then("reaping_slash_1", Animation.LoopType.LOOP));
                    case NIGHTS_EMBRACE -> state.getController().setAnimation(RawAnimation.begin().then("nights_embrace_1", Animation.LoopType.LOOP));
                    case RIPPLE_FANG -> state.getController().setAnimation(RawAnimation.begin().then("ripple_fang_1", Animation.LoopType.LOOP));
                    case BLADES_REACH -> state.getController().setAnimation(RawAnimation.begin().then("blades_reach_1", Animation.LoopType.LOOP));
                    case SOUL_REAPER -> state.getController().setAnimation(RawAnimation.begin().then("soul_reaper_1", Animation.LoopType.LOOP));
                    case DIMINISHING_LIGHT -> state.getController().setAnimation(RawAnimation.begin().then("diminishing_light_1", Animation.LoopType.LOOP));
                    case DARKNESS_RISE -> state.getController().setAnimation(RawAnimation.begin().then("darkness_rise_1", Animation.LoopType.LOOP));
                    case ENGULF -> state.getController().setAnimation(RawAnimation.begin().then("engulf_1", Animation.LoopType.LOOP));
                    case BLACKFLAME_SNAKE -> state.getController().setAnimation(RawAnimation.begin().then("blackflame_snake_1", Animation.LoopType.LOOP));
                    case DEATHBRINGERS_GRASP -> state.getController().setAnimation(RawAnimation.begin().then("deaths_grasp_1", Animation.LoopType.LOOP));
                    default -> state.getController().setAnimation(RawAnimation.begin().then("empty_1", Animation.LoopType.LOOP));
                }
            } else {
                switch (this.getAttackAnimation()) {
                    case TRINITY -> state.getController().setAnimation(RawAnimation.begin().then("trinity_2", Animation.LoopType.LOOP));
                    case NIGHTS_EMBRACE -> state.getController().setAnimation(RawAnimation.begin().then("nights_embrace_2", Animation.LoopType.LOOP));
                    case RIPPLE_FANG -> state.getController().setAnimation(RawAnimation.begin().then("ripple_fang_2", Animation.LoopType.LOOP));
                    case BLADES_REACH -> state.getController().setAnimation(RawAnimation.begin().then("blades_reach_2", Animation.LoopType.LOOP));
                    case SOUL_REAPER -> state.getController().setAnimation(RawAnimation.begin().then("soul_reaper_2", Animation.LoopType.LOOP));
                    case DIMINISHING_LIGHT -> state.getController().setAnimation(RawAnimation.begin().then("diminishing_light_2", Animation.LoopType.LOOP));
                    case DARKNESS_RISE -> state.getController().setAnimation(RawAnimation.begin().then("darkness_rise_2", Animation.LoopType.LOOP));
                    case ECLIPSE -> state.getController().setAnimation(RawAnimation.begin().then("eclipse_2", Animation.LoopType.LOOP));
                    case ENGULF -> state.getController().setAnimation(RawAnimation.begin().then("engulf_2", Animation.LoopType.LOOP));
                    case BLACKFLAME_SNAKE -> state.getController().setAnimation(RawAnimation.begin().then("blackflame_snake_2", Animation.LoopType.LOOP));
                    case LUNAR_DISPLACEMENT -> state.getController().setAnimation(RawAnimation.begin().then("lunar_displacement_2", Animation.LoopType.LOOP));
                    case DEATHBRINGERS_GRASP -> state.getController().setAnimation(RawAnimation.begin().then("deaths_grasp_2", Animation.LoopType.LOOP));
                    default -> state.getController().setAnimation(RawAnimation.begin().then("empty_2", Animation.LoopType.LOOP));
                }
            }
        }
        return PlayState.CONTINUE;
    }

    private PlayState idle(AnimationState<?> state) {
        if (this.isDeadOrDying() || this.getAttackAnimation().equals(Attacks.DEATH) || this.getDeathTicks() > 0) {
            if (this.isPhaseTwo()) {
                state.getController().setAnimation(RawAnimation.begin().then("death_2", Animation.LoopType.LOOP));
            } else {
                state.getController().setAnimation(RawAnimation.begin().then("death_1", Animation.LoopType.LOOP));
            }
        } else {
            if (this.isInitiatingPhaseTwo()) {
                return PlayState.STOP;
            } else {
                if (this.isPhaseTwo()) {
                    state.getController().setAnimation(RawAnimation.begin().then("wings_2", Animation.LoopType.LOOP));
                } else {
                    state.getController().setAnimation(RawAnimation.begin().then("wings_1", Animation.LoopType.LOOP));
                }
            }
        }
        return PlayState.CONTINUE;
    }

    private PlayState cape(AnimationState<?> state) {
        if (!this.isInitiatingPhaseTwo() && this.isPhaseTwo()) {
            state.getController().setAnimation(RawAnimation.begin().then("cape_2", Animation.LoopType.LOOP));
        }
        return PlayState.CONTINUE;
    }

    private PlayState flying(AnimationState<?> state) {
        if (!this.isFlying()) {
            return PlayState.STOP;
        } else {
            if (this.isPhaseTwo()) {
                state.getController().setAnimation(RawAnimation.begin().then("flying_2", Animation.LoopType.LOOP));
            } else {
                state.getController().setAnimation(RawAnimation.begin().then("flying_1", Animation.LoopType.LOOP));
            }
        }
        return PlayState.CONTINUE;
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
    }

    @Override
    public void tickDeath() {
        this.deathTicks++;
        if (this.deathTicks == this.getTicksUntilDeath() && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EntityEvent.POOF);
            CustomDeathHandler.deathExplosionEvent(this.level(), this.position(), SoundRegistry.DAWNBREAKER_EVENT, ParticleTypes.LARGE_SMOKE, ParticleTypes.SOUL_FIRE_FLAME);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Nullable
    public DayStalker getPartner(ServerLevel world) {
        return (DayStalker) world.getEntity(this.getPartnerUuid());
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

    public int[] getAliveSummonsList() {
        return this.aliveSummons;
    }

    public void setAliveSummons(int[] aliveSummonsList) {
        this.aliveSummons = aliveSummonsList;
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
        nbt.putIntArray("summons", this.getAliveSummonsList());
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
        if (nbt.contains("summons")) {
            this.setAliveSummons(nbt.getIntArray("summons"));
        }
    }

    public boolean isEmpowered() {
        return (!this.level().isClientSide && this.level().isNight()) || this.isPhaseTwo();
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
        return BossConfig.night_prowler_is_fire_immune;
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return BossConfig.night_prowler_has_inverted_heal_and_harm;
    }

    @Override
    public boolean canDisableShield() {
        return BossConfig.night_prowler_disables_shields;
    }

    public static AttributeSupplier.Builder createBossAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 120D)
                .add(Attributes.MAX_HEALTH, BossConfig.night_prowler_health)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 20.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 10.0D)
                .add(Attributes.ARMOR, BossConfig.night_prowler_armor)
                .add(Attributes.FLYING_SPEED, 0.8D);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "attacks", 0, this::attacks));
        controllers.add(new AnimationController<>(this, "idle", 0, this::idle));
        controllers.add(new AnimationController<>(this, "flying", 0, this::flying));
        controllers.add(new AnimationController<>(this, "cape", 0, this::cape));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    public enum Attacks {
        IDLE, DEATH, SPAWN, TRINITY, REAPING_SLASH, NIGHTS_EMBRACE, RIPPLE_FANG, BLADES_REACH, SOUL_REAPER,
        DIMINISHING_LIGHT, DARKNESS_RISE, ECLIPSE, ENGULF, BLACKFLAME_SNAKE, LUNAR_DISPLACEMENT, DEATHBRINGERS_GRASP
    }

    @Override
    public int getXp() {
        return (int) BossConfig.night_prowler_xp;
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
        if (this.isInitiatingPhaseTwo()) {
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 30));
            this.phaseTwoTicks++;
            this.setFlying(false);
            int maxHealTicks = this.phaseTwoMaxTransitionTicks - 40;
            float healPerTick = this.getMaxHealth() / maxHealTicks;
            this.heal(healPerTick);
            if (this.phaseTwoTicks == 78) {
                this.level().playSound(null, this.blockPosition(), SoundRegistry.PARTNER_DIES, SoundSource.HOSTILE, 1f, 1f);
            }
            if (this.phaseTwoTicks == 81) {
                this.level().playSound(null, this.blockPosition(), SoundRegistry.DAWNBREAKER_EVENT, SoundSource.HOSTILE, 1f, 1f);
                if (!level().isClientSide) {
                    ParticleHandler.particleSphereList(this.level(), 1000, this.getX(), this.getY(), this.getZ(), 1f, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.LARGE_SMOKE);
                }
                NightProwlerGoal placeHolder = new NightProwlerGoal(this, 1D, true);
                placeHolder.aoe(this.getBoundingBox().inflate(4D), 50f, 4f, true);
            }
            if (this.phaseTwoTicks >= phaseTwoMaxTransitionTicks) {
                this.setPhaseTwo(true);
                this.setInitiatePhaseTwo(false);
            }
        }
        if (this.isSpawning()) {
            this.spawnTicks++;
            if (this.spawnTicks >= this.maxSpawnTicks) {
                this.setAttackAnimation(NightProwler.Attacks.IDLE);
            }
        }
        this.setRemainingAniTicks(Math.max(this.getRemainingAniTicks() - 1, 0));
        if (this.getRemainingAniTicks() <= 0 && this.shouldWaitAnimation()) {
            this.setWaitAnimation(false);
            this.setAttackAnimation(NightProwler.Attacks.IDLE);
            this.getNavigation().stop();
        }
    }

    @Override
    public boolean isSpawning() {
        return this.getAttackAnimation().equals(NightProwler.Attacks.SPAWN);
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
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInitiatingPhaseTwo()) {
            return false;
        }
        if (source.is(DamageTypes.FALL)) {
            return false;
        }
        if (this.isEmpowered() && this.getAttackAnimation().equals(Attacks.IDLE) && !this.isFlying()
                && this.random.nextDouble() < BossConfig.night_prowler_teleport_chance * (source.is(DamageTypeTags.IS_PROJECTILE) ? 1.5f : 1)
                && source.getEntity() instanceof LivingEntity attacker) {
            if (this.distanceToSqr(attacker) > 250D) {
                double x = attacker.getX() + this.random.nextInt(12) - 6;
                double y = attacker.getY();
                double z = attacker.getZ() + this.random.nextInt(12) - 6;
                if (this.teleportTo(x, y, z)) {
                    return false;
                }
            } else {
                if (this.teleportAway()) {
                    return false;
                }
            }
        }
        if (this.isEmpowered() && source.is(DamageTypeTags.IS_PROJECTILE) && !this.isProjectileWhitelisted(source)
                && this.getHealth() < this.getMaxHealth() * BossConfig.night_prowler_projectile_heal_below_percent_health) {
            this.playSound(SoundEvents.BEACON_POWER_SELECT, 1f, 1f);
            this.heal(BossConfig.night_prowler_projectile_heal_amount);
            return false;
        }
        if (this.getAttackAnimation().equals(Attacks.ECLIPSE)) {
            amount = amount * 0.75f;
        }
        if (source.is(DamageTypes.EXPLOSION)) {
            amount = amount * 0.25f;
        }
        return super.hurt(source, amount);
    }

    @SuppressWarnings({"deprecation"})
    public boolean teleportTo(double x, double y, double z) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos(x, y, z);
        while (mutable.getY() > this.level().getMinBuildHeight() && !this.level().getBlockState(mutable).blocksMotion()) {
            mutable.move(Direction.DOWN);
        }
        BlockState blockState = this.level().getBlockState(mutable);
        boolean bl = blockState.blocksMotion();
        boolean bl2 = blockState.getFluidState().is(FluidTags.WATER);
        if (!bl || bl2) {
            return false;
        }
        Vec3 vec3d = this.position();
        boolean bl3 = this.randomTeleport(x, y, z, true);
        if (bl3) {
            this.level().gameEvent(GameEvent.TELEPORT, vec3d, GameEvent.Context.of(this));
            if (!this.isSilent()) {
                this.level().playSound(null, this.xo, this.yo, this.zo, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0f, 1.0f);
                this.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0f, 1.0f);
            }
        }
        return bl3;
    }

    public boolean teleportAway() {
        if (this.level().isClientSide() || !this.isAlive()) {
            return false;
        }
        double d = this.getX() + (this.getRandom().nextDouble() - 0.5) * 32;
        double e = this.getY() + (double)(this.getRandom().nextInt(16) - 4);
        double f = this.getZ() + (this.getRandom().nextDouble() - 0.5) * 32;
        return this.teleportTo(d, e, f);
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

    /**
     * Sets particle state.
     * <p>- 0 is idle or false</p>
     * <p>- 1 is TRINITY</p>
     * <p>- 2 is SOUL_REAPER/ENGULF slam attack</p>
     * <p>- 3 is SOUL_REAPER X-slash attack</p>
     * <p>- 4 is ECLIPSE particles and portal</p>
     * @param type Set the particle state
     */
    public void setParticleState(int type) {
        this.entityData.set(SPAWN_PARTICLES_STATE, type);
    }

    /**
     * Gets the particle state.
     * <p>- 0 is idle or false</p>
     * <p>- 1 is TRINITY</p>
     * <p>- 2 is SOUL_REAPER/ENGULF slam attack</p>
     * <p>- 3 is SOUL_REAPER X-slash attack</p>
     * <p>- 4 is ECLIPSE particles and portal</p>
     */
    public int getParticleState() {
        return this.entityData.get(SPAWN_PARTICLES_STATE);
    }

    /**
     * Mainly a client sided variable determining the tick count of the ECLIPSE portal and particles
     */
    public int getOpenPortalTicks() {
        return this.openPortalTicks;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            if (this.getHealth() < this.getMaxHealth() * BossConfig.night_prowler_projectile_heal_below_percent_health) {
                for (int i = 0; i < 2; i++) {
                    this.level().addParticle(ParticleRegistry.DAZZLING_PARTICLE, this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D), 0.0D, 0.0D, 0.0D);
                }
            }
            switch (this.getParticleState()) {
                case 1 -> {
                    if (this.getTargetPos() != null) {
                        for (int i = 0; i < 500; ++i) {
                            RandomSource random = this.getRandom();
                            Vec3 pos = this.getTargetPos().getCenter();
                            double d = random.nextGaussian() * 0.05D;
                            double e = random.nextGaussian() * 0.05D;
                            double newX = (random.nextDouble() - 0.5D + random.nextGaussian() * 0.15D + d);
                            double newZ = (random.nextDouble() - 0.5D + random.nextGaussian() * 0.15D + e);
                            double newY = (random.nextDouble() - 0.5D + random.nextDouble() * 0.5D) / 2;
                            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, pos.x(), pos.y(), pos.z(), newX, newY, newZ);
                            this.level().addParticle(ParticleRegistry.NIGHTFALL_PARTICLE, pos.x(), pos.y(), pos.z(), newX, newY, newZ);
                            this.level().addParticle(ParticleTypes.LARGE_SMOKE, pos.x(), pos.y(), pos.z(), newX, newY, newZ);
                        }
                    }
                }
                case 2 -> {
                    if (this.getTargetPos() != null) {
                        for (int i = 0; i < 250; ++i) {
                            RandomSource random = this.getRandom();
                            Vec3 pos = this.getTargetPos().getCenter();
                            double d = random.nextGaussian() * 0.05D;
                            double e = random.nextGaussian() * 0.05D;
                            double newX = (random.nextDouble() - 0.5D + random.nextGaussian() * 0.15D + d) / 2;
                            double newZ = (random.nextDouble() - 0.5D + random.nextGaussian() * 0.15D + e) / 2;
                            double newY = (random.nextDouble() - 0.5D + random.nextDouble() * 0.5D) / 4;
                            this.level().addParticle(ParticleTypes.LARGE_SMOKE, pos.x(), pos.y(), pos.z(), newX, newY, newZ);
                            this.level().addParticle(ParticleTypes.CLOUD, pos.x(), pos.y(), pos.z(), newX, newY, newZ);
                            this.level().addParticle(ParticleRegistry.DARK_STAR, pos.x(), pos.y(), pos.z(), newX, newY, newZ);
                        }
                    }
                }
                case 3 -> {
                    for (int t = -90; t < 90; t++) {
                        double rad = Math.toRadians(t);
                        int out = 4;
                        float yaw = (float) Math.toRadians(this.getYRot() + 90);
                        double x1 = out * Math.cos(rad);
                        double y1 = out * Math.sin(rad);
                        double z1 = out * Math.sin(rad);
                        Vec3 vec1 = new Vec3(x1, y1, z1).yRot(-yaw).add(this.getEyePosition().add(0, -1, 0));

                        double x2 = out * Math.cos(rad);
                        double y2 = out * Math.sin(rad);
                        double z2 = -out * Math.sin(rad);
                        Vec3 vec2 = new Vec3(x2, y2, z2).yRot(-yaw).add(this.getEyePosition().add(0, -1, 0));

                        int div = 75;
                        this.level().addParticle(ParticleRegistry.DARK_STAR, vec1.x, vec1.y, vec1.z,
                                this.random.nextGaussian()/div, this.random.nextGaussian()/div, this.random.nextGaussian()/div);
                        this.level().addParticle(ParticleRegistry.DAZZLING_PARTICLE, vec2.x, vec2.y, vec2.z,
                                this.random.nextGaussian()/div, this.random.nextGaussian()/div, this.random.nextGaussian()/div);
                    }
                }
                case 4 -> {
                    this.openPortalTicks++;
                    float radius = this.getOpenPortalTicks() >= 30 && this.getOpenPortalTicks() <= 190 ? NightProwlerGoal.PORTAL_RADIUS : 0f;
                    if (radius != 0 && this.tickCount % 8 == 0) {
                        for (int i = 0; i < 360; i++) {
                            float offsetX = (float) (radius * Math.cos(i));
                            float offsetZ = (float) (radius * Math.sin(i));
                            double particleX = this.getX() + offsetX;
                            double particleY = this.getY() + 8f;
                            double particleZ = this.getZ() + offsetZ;
                            this.level().addParticle(
                                    ParticleTypes.LARGE_SMOKE, particleX, particleY, particleZ, 0, 0, 0);
                        }
                    }
                }
                default -> this.openPortalTicks = 0;
            }
        }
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

    @Override
    public String[] getWhitelistedProjectiles() {
        return BossConfig.night_prowler_projectile_immunity_whitelist;
    }

    @Override
    public String[] getBlacklistedStatusEffects() {
        return BossConfig.night_prowler_status_effect_blacklist;
    }
}
