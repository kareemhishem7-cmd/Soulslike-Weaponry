package net.soulsweaponry.entity.mobs;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.ai.goal.MoonknightGoal;
import net.soulsweaponry.networking.PacketHelper;
import net.soulsweaponry.networking.S2C.packets.StopBossMusicS2C;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.CustomDeathHandler;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.animation.keyframe.event.ParticleKeyframeEvent;
import com.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;

public class Moonknight extends BossEntity implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    public int deathTicks;
    private int spawnTicks;
    private int phaseTransitionTicks;
    private final int phaseTransitionMaxTicks = 120;
    private final List<EntityType<?>> absorbedProjectileTypes = new ArrayList<>();
    private final List<Float> absorbedProjectileDamage = new ArrayList<>();
    public float prevBeamHeight;
    @Environment(EnvType.CLIENT)
    public float renderBeamHeight;

    private static final EntityDataAccessor<Boolean> SPAWNING = SynchedEntityData.defineId(Moonknight.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> INITIATE_PHASE_2 = SynchedEntityData.defineId(Moonknight.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> PHASE_2 = SynchedEntityData.defineId(Moonknight.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CAN_BEAM = SynchedEntityData.defineId(Moonknight.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_SWORD_CHARGING = SynchedEntityData.defineId(Moonknight.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ATTACK = SynchedEntityData.defineId(Moonknight.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> BEAM_LOCATION = SynchedEntityData.defineId(Moonknight.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Float> BEAM_HEIGHT = SynchedEntityData.defineId(Moonknight.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> INITIATED_PHASE_2 = SynchedEntityData.defineId(Moonknight.class, EntityDataSerializers.BOOLEAN);

    public Moonknight(EntityType<? extends Monster> entityType, Level world) {
        super(entityType, world, BossBarColor.WHITE);
    }

    public static AttributeSupplier.Builder createBossAttributes() {
        return Monster.createMonsterAttributes()
        .add(Attributes.FOLLOW_RANGE, 50D)
        .add(Attributes.MAX_HEALTH, BossConfig.fallen_icon_health)
        .add(Attributes.MOVEMENT_SPEED, 0.15D)
        .add(Attributes.ATTACK_DAMAGE, 15.0D)
        .add(Attributes.KNOCKBACK_RESISTANCE, 10.0D)
        .add(Attributes.ARMOR, BossConfig.fallen_icon_armor);
    }

    @Override
    protected int calculateFallDamage(float fallDistance, float damageMultiplier) {
        return fallDistance > 6 ? super.calculateFallDamage(fallDistance, damageMultiplier) : 0;
    }

    public void setSpawning(boolean bl) {
        this.entityData.set(SPAWNING, bl);
    }

    @Override
    public boolean isSpawning() {
        return this.entityData.get(SPAWNING);
    }

    public void initiatePhaseTwo(boolean bl) {
        this.entityData.set(INITIATE_PHASE_2, bl);
    }

    public boolean isInitiatingPhaseTwo() {
        return this.entityData.get(INITIATE_PHASE_2);
    }

    public void setPhaseTwo(boolean bl) {
        this.entityData.set(PHASE_2, bl);
    }

    public boolean isPhaseTwo() {
        return this.entityData.get(PHASE_2);
    }

    public void setCanBeam(boolean bl) {
        this.entityData.set(CAN_BEAM, bl);
    }

    public boolean getCanBeam() {
        return this.entityData.get(CAN_BEAM);
    }

    public void setBeamLocation(BlockPos pos) {
        this.entityData.set(BEAM_LOCATION, pos);
    }
    
    public BlockPos getBeamLocation() {
        return this.entityData.get(BEAM_LOCATION);
    }

    public void setBeamHeight(float fl) {
        this.entityData.set(BEAM_HEIGHT, fl);
    }

    public float getBeamHeight() {
        return this.entityData.get(BEAM_HEIGHT);
    }

    public void setChargingSword(boolean bl) {
        this.entityData.set(IS_SWORD_CHARGING, bl);
    }

    public boolean isSwordCharging() {
        return this.entityData.get(IS_SWORD_CHARGING);
    }

    public void setInitiatedPhaseTwo(boolean bl) {
        this.entityData.set(INITIATED_PHASE_2, bl);
    }

    public boolean initiatedPhaseTwo() {
        return this.entityData.get(INITIATED_PHASE_2);
    }

    public List<EntityType<?>> getAbsorbedProjectileTypes() {
        return absorbedProjectileTypes;
    }

    public List<Float> getAbsorbedProjectileDamage() {
        return absorbedProjectileDamage;
    }

    public void clearAbsorbedProjectiles() {
        this.absorbedProjectileTypes.clear();
        this.absorbedProjectileDamage.clear();
    }

    public void setPhaseOneAttack(MoonknightPhaseOne phaseOneAttack) {
        for (int i = 0; i < MoonknightPhaseOne.values().length; i++) {
            if (MoonknightPhaseOne.values()[i].equals(phaseOneAttack)) {
                this.entityData.set(ATTACK, i);
                return;
            }
        }
    }

    public MoonknightPhaseOne getPhaseOneAttack() {
        return MoonknightPhaseOne.values()[this.entityData.get(ATTACK)];
    }

    public void setPhaseTwoAttack(MoonknightPhaseTwo phaseTwoAttack) {
        for (int i = 0; i < MoonknightPhaseTwo.values().length; i++) {
            if (MoonknightPhaseTwo.values()[i].equals(phaseTwoAttack)) {
                this.entityData.set(ATTACK, i);
                return;
            }
        }
    }

    public MoonknightPhaseTwo getPhaseTwoAttack() {
        return MoonknightPhaseTwo.values()[this.entityData.get(ATTACK)];
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInitiatingPhaseTwo()) {
            return false;
        }
        if (!this.isPhaseTwo() && this.getHealth() - amount < 1f) {
            if (this.level() instanceof ServerLevel serverWorld) {
                PacketHelper.sendToAllPlayersS2C(serverWorld, this.blockPosition(), new StopBossMusicS2C(this.getBossMusic().getLocation()));
                this.setPlayingMusic(false);
            }
            this.removeAllEffects();
            this.initiatePhaseTwo(true);
            level().playSound(null, this.blockPosition(), SoundRegistry.KNIGHT_DEATH_EVENT, SoundSource.HOSTILE, 1f, 1f);
            return false;
        }
        if (this.isInvulnerableTo(source)) {
           return false;
        } else {
            Entity entity = source.getDirectEntity();
            if (entity instanceof Projectile projectile && !this.isProjectileWhitelisted(projectile) && entity.blockPosition() != null) {
                ParticleHandler.particleSphereList(this.level(), 10, entity.getX(), entity.getY(), entity.getZ(), ParticleEvents.DARK_EXPLOSION_LIST, 0.3f);
                if (projectile.getOwner() != null && projectile.getOwner().equals(this)) {
                    projectile.discard();
                    return false;
                }
                // Add three of the same to spice the attack up
                for (int i = 0; i < 3; i++) {
                    this.absorbedProjectileTypes.add(projectile.getType());
                    this.absorbedProjectileDamage.add(amount);
                }
                return false;
            }
            return super.hurt(source, amount);
        }
    }

    @Override
    public String[] getWhitelistedProjectiles() {
        return BossConfig.fallen_icon_projectile_immunity_whitelist;
    }

    @Override
    public String[] getBlacklistedStatusEffects() {
        return BossConfig.fallen_icon_status_effect_blacklist;
    }

    @Override
    public int getXp() {
        return (int) BossConfig.fallen_icon_xp;
    }

    @Override
    public void tick() {
        this.prevBeamHeight = this.getBeamHeight();
        super.tick();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isInitiatingPhaseTwo()) {
            this.phaseTransitionTicks++;
            this.tryToPlayBossMusic();
            if (this.phaseTransitionTicks >= 40) {
                int maxHealTicks = this.phaseTransitionMaxTicks - 40;
                float healPerTick = this.getMaxHealth() / maxHealTicks;
                this.heal(healPerTick);
                if (this.phaseTransitionTicks <= 92) {
                    if (!this.level().isClientSide) {
                        ParticleHandler.particleOutburstMap(this.level(), 30, this.getX(), this.getY(), this.getZ(), ParticleEvents.OBLITERATE_MAP, 1f);
                    }
                }
            }
            if (this.phaseTransitionTicks == 89) {
                CustomDeathHandler.deathExplosionEvent(this.level(), this.position(), SoundRegistry.DAWNBREAKER_EVENT, ParticleRegistry.NIGHTFALL_PARTICLE, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.LARGE_SMOKE);
            }
            if (this.phaseTransitionTicks == 96) {
                this.setInitiatedPhaseTwo(true);
            }
            if (this.phaseTransitionTicks >= this.phaseTransitionMaxTicks) {
                this.setPhaseTwo(true);
                this.initiatePhaseTwo(false);
                this.setPhaseTwoAttack(MoonknightPhaseTwo.IDLE);
                this.setCustomName(Component.translatable("entity.soulsweapons.moonknight_phase_2"));
                this.bossBar.setColor(BossBarColor.BLUE);
            }
        }
        this.breakSurroundingBlocks();
    }

    @Override
    public SoundEvent getBossMusic() {
        return SoundRegistry.FALLEN_ICON_SONG;
    }

    @Override
    public boolean hasBossMusic() {
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.isSpawning()) {
            this.spawnTicks++;
            this.summonParticles();
            if (this.spawnTicks % 10 == 0) {
                this.level().playSound(null, this.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1f, 1f);
            }
            if (this.spawnTicks >= 80) {
                this.setSpawning(false);
                this.setPhaseOneAttack(MoonknightPhaseOne.IDLE);
            }
        }
        if (this.level().isClientSide && !this.isDeadOrDying() && this.isPhaseTwo() && this.getPhaseTwoAttack().equals(MoonknightPhaseTwo.CORE_BEAM) && this.getCanBeam() && !this.isPosNullish(this.getBeamLocation())) {
            Vec3 start = this.position().add(0, 6f, 0);
            Vec3 end = this.getBeamLocation().getCenter().add(0, this.renderBeamHeight, 0);
            Vec3 between = new Vec3(end.x() - start.x(), end.y() - start.y(), end.z() - start.z());
            int numberOfParticles = 20;
            double stepSize = 1.0 / numberOfParticles;
            for (double progress = 0; progress < 1.0; progress += stepSize) {
                Vec3 particlePos = start.add(between.scale(progress));
                //Looks like wind blows particles away
                this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, particlePos.x(), particlePos.y(), particlePos.z(), this.random.nextDouble() - .05f, this.random.nextDouble() - .05f, this.random.nextDouble() - .05f);
            }
            double d = this.random.nextGaussian() * 0.05D;
            double q = this.random.nextGaussian() * 0.05D;
            for(int i = 0; i < 2; ++i) {
                double newX = this.random.nextDouble() - 0.5D + this.random.nextGaussian() * 0.15D + d;
                double newZ = this.random.nextDouble() - 0.5D + this.random.nextGaussian() * 0.15D + q;
                double newY = this.random.nextDouble() - 0.5D + this.random.nextDouble() * 0.5D;
                this.level().addParticle(ParticleTypes.WAX_OFF, this.getX(), this.getY() + 5.5f, this.getZ(), newX*25, newY*18, newZ*25);
            }
        }
        if (this.isPhaseTwo() && !this.isDeadOrDying() && this.isSwordCharging()) {
            if (this.getPhaseTwoAttack().equals(MoonknightPhaseTwo.IDLE)) this.setChargingSword(false);
        }
    }

    private boolean isPosNullish(BlockPos pos) {
        return pos.getX() == 0 && pos.getY() == 0 && pos.getZ() == 0;
    }

    private void summonParticles() {
        if (level().isClientSide) {
            for(int i = 0; i < 50; ++i) {
                RandomSource random = this.getRandom();
                double d = random.nextGaussian() * 0.05D;
                double e = random.nextGaussian() * 0.05D;
                double newX = random.nextDouble() - 0.5D + random.nextGaussian() * 0.15D + d;
                double newZ = random.nextDouble() - 0.5D + random.nextGaussian() * 0.15D + e;
                double newY = random.nextDouble() - 0.5D + random.nextDouble() * 0.5D;
                level().addParticle(ParticleTypes.SOUL, this.getX(), this.getY(), this.getZ(), newX/2, newY/2, newZ/2);
                level().addParticle(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(), this.getZ(), newX/2, newY/2, newZ/2);
            }
        }
    }

    @Override
    public int getTicksUntilDeath() {
        return 100;
    }

    @Override
    public int getDeathTicks() {
        return this.deathTicks;
    }

    @Override
    public void setDeath() {
    }

    @Override
    public void tickDeath() {
        this.deathTicks++;
        if (this.deathTicks == 40 && this.blockPosition() != null) this.level().playSound(null, this.blockPosition(), SoundRegistry.KNIGHT_DEATH_LAUGH_EVENT, SoundSource.HOSTILE , 1f, 1f);
        if (this.deathTicks >= this.getTicksUntilDeath() && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EntityEvent.POOF);
            CustomDeathHandler.deathExplosionEvent(this.level(), this.position(), SoundRegistry.DAWNBREAKER_EVENT, ParticleRegistry.NIGHTFALL_PARTICLE, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.LARGE_SMOKE);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public boolean fireImmune() {
        return BossConfig.fallen_icon_is_fire_immune;
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return BossConfig.fallen_icon_has_inverted_heal_and_harm;
    }

    @Override
    public boolean canDisableShield() {
        return BossConfig.fallen_icon_disables_shields;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        AnimationController<Moonknight> main = new AnimationController<>(this, "main", 0, this::mainAnimations);
        AnimationController<Moonknight> cape = new AnimationController<>(this, "cape", 0, this::cape);
        AnimationController<Moonknight> phase = new AnimationController<>(this, "phase", 0, this::phase);
        AnimationController<Moonknight> heart = new AnimationController<>(this, "heart", 0, this::heart);
        controllers.add(main);
        controllers.add(cape);
        controllers.add(phase);
        controllers.add(heart);
        main.setParticleKeyframeHandler(this::particleListener);
    }

    private void particleListener(ParticleKeyframeEvent<Moonknight> moonknightParticleKeyframeEvent) {
        this.setChargingSword(!this.isSwordCharging());
    }

    @Override
	protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MoonknightGoal(this));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(5, (new HurtByTargetGoal(this)).setAlertOthers());
		super.registerGoals();
	}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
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

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SPAWNING, false);
        builder.define(PHASE_2, false);
        builder.define(INITIATE_PHASE_2, false);
        builder.define(CAN_BEAM, false);
        builder.define(IS_SWORD_CHARGING, false);
        builder.define(ATTACK, 0);
        builder.define(BEAM_LOCATION, BlockPos.ZERO);
        builder.define(BEAM_HEIGHT, 0f);
        builder.define(INITIATED_PHASE_2, false);
    }

    private PlayState heart(AnimationState<?> state) {
        state.getController().setAnimation(RawAnimation.begin().thenPlay("idle_heart"));
        return PlayState.CONTINUE;
    }

    private PlayState phase(AnimationState<?> state) {
        if (this.isInitiatingPhaseTwo()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("idle"));
        } else if (this.isPhaseTwo()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("phase_2"));
        } else {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("phase_1"));
        }
        return PlayState.CONTINUE;
    }

    private PlayState cape(AnimationState<?> state) {
        state.getController().setAnimation(RawAnimation.begin().thenPlay("idle_cape"));
        return PlayState.CONTINUE;
    }

    private PlayState mainAnimations(AnimationState<?> state) {
        if (this.isDeadOrDying()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("death_phase_2"));
        } else if (this.isSpawning()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("spawn_phase_1"));
        } else if (this.isInitiatingPhaseTwo()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("initiate_phase_2"));
        } else {
            if (this.isPhaseTwo()) {
                switch (this.getPhaseTwoAttack()) {
                    case BLINDING_LIGHT ->
                            state.getController().setAnimation(RawAnimation.begin().thenPlay("blinding_light"));
                    case CORE_BEAM ->
                            state.getController().setAnimation(RawAnimation.begin().thenPlay("core_beam_phase_2"));
                    case IDLE -> {
                        if (this.isAggressive()) {
                            state.getController().setAnimation(RawAnimation.begin().thenPlay("walk"));
                        } else {
                            state.getController().setAnimation(RawAnimation.begin().thenPlay("idle"));
                        }
                    }
                    case MOONFALL ->
                            state.getController().setAnimation(RawAnimation.begin().thenPlay("obliterate_phase_2"));
                    case MOONVEIL ->
                            state.getController().setAnimation(RawAnimation.begin().thenPlay("moon_explosion_phase_2"));
                    case SWORD_OF_LIGHT ->
                            state.getController().setAnimation(RawAnimation.begin().thenPlay("sword_of_light_phase_2"));
                    case THRUST -> state.getController().setAnimation(RawAnimation.begin().thenPlay("thrust_phase_2"));
                    case RUPTURE -> state.getController().setAnimation(RawAnimation.begin().thenPlay("rupture_phase_2"));
                    case HEAVY_SWING -> state.getController().setAnimation(RawAnimation.begin().thenPlay("heavy_swing_phase_2"));
                    case UNBREAKABLE -> state.getController().setAnimation(RawAnimation.begin().thenPlay("unbreakable"));
                }
            } else {
                switch (this.getPhaseOneAttack()) {
                    case BLINDING_LIGHT ->
                            state.getController().setAnimation(RawAnimation.begin().thenPlay("blinding_light"));
                    case IDLE -> {
                        if (this.isAggressive()) {
                            state.getController().setAnimation(RawAnimation.begin().thenPlay("walk"));
                        } else {
                            state.getController().setAnimation(RawAnimation.begin().thenPlay("idle"));
                        }
                    }
                    case MACE_OF_SPADES ->
                            state.getController().setAnimation(RawAnimation.begin().thenPlay("mace_of_spades_phase_1"));
                    case OBLITERATE ->
                            state.getController().setAnimation(RawAnimation.begin().thenPlay("obliterate_phase_1"));
                    case RUPTURE ->
                            state.getController().setAnimation(RawAnimation.begin().thenPlay("rupture_phase_1"));
                    case SUMMON ->
                            state.getController().setAnimation(RawAnimation.begin().thenPlay("summon_warriors_phase_1"));
                    case UNBREAKABLE -> state.getController().setAnimation(RawAnimation.begin().thenPlay("unbreakable"));
                }
            }
        }
        return PlayState.CONTINUE;
    }

    public enum MoonknightPhaseOne {
        IDLE,
        MACE_OF_SPADES,
        OBLITERATE,
        SUMMON,
        RUPTURE,
        BLINDING_LIGHT,
        UNBREAKABLE
    }

    public enum MoonknightPhaseTwo {
        IDLE,
        SWORD_OF_LIGHT,
        MOONFALL,
        MOONVEIL,
        THRUST,
        BLINDING_LIGHT,
        CORE_BEAM,
        RUPTURE,
        HEAVY_SWING,
        UNBREAKABLE
    }
    /* 
     * NB!!! So there was a bug in the Goal class where while using a certain attack, all attacks would stop.
     * That was because the index of the attack in phase 2 enum and the phase one spawn enum were the same 
     * (it was SWORD_OF_LIGHT vs SPAWN). So even though they were two different constants, it would
     * still think that when it attacked, it was spawning, and since the goal stops ticking if it is spawning (to
     * prevent the boss from attacking early), the boss would simply freeze forever. 
     * It could have something to do with the fact that the boss passes integers it generates based on the enum value
     * array index, haven't bothered looking into it. All I know is that in my desperate attempt to make the code better
     * and more readable, it got worse and just overall chaotic. At least I have learned my lesson.
     * Will I ever re-do the whole thing again one day? Maybe.
     */
}
