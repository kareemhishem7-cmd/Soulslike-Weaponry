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
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.ai.goal.NightShadeGoal;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.CustomDeathHandler;
import org.jetbrains.annotations.Nullable;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.util.GeckoLibUtil;

import java.util.UUID;

public class NightShade extends BossEntity implements GeoEntity, TraceableEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private int spawnTicks;
    public int deathTicks;
    private boolean isCopy = false;
    private boolean healthUpdated = false;
    private boolean hasDuplicated = false;
    private int duplicateTicks;
    private UUID ownerUuid;

    protected static final EntityDataAccessor<Integer> ATTACK_STATE = SynchedEntityData.defineId(NightShade.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Boolean> CHARGING = SynchedEntityData.defineId(NightShade.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<BlockPos> POS = SynchedEntityData.defineId(NightShade.class, EntityDataSerializers.BLOCK_POS);

    public NightShade(EntityType<? extends NightShade> entityType, Level world) {
        super(entityType, world, BossEvent.BossBarColor.BLUE);
        this.moveControl = new ShadeMoveControl(this);
    }

    public static AttributeSupplier.Builder createBossAttributes() {
        return Monster.createMonsterAttributes()
        .add(Attributes.FOLLOW_RANGE, 65D)
        .add(Attributes.MAX_HEALTH, BossConfig.frenzied_shade_health)
        .add(Attributes.ARMOR, BossConfig.frenzied_shade_armor)
        .add(Attributes.MOVEMENT_SPEED, 0.3D)
        .add(Attributes.ATTACK_DAMAGE, 10D);
    }

    @Override
	protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(4, new NightShadeGoal(this));
        this.goalSelector.addGoal(7, new Emerge());
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(5, (new HurtByTargetGoal(this)).setAlertOthers());
	}

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CHARGING, false);
        builder.define(ATTACK_STATE, 0);
        builder.define(POS, BlockPos.ZERO);
    }

    /**
     * @return If the uuid is not null, then it is the original shade that spawned this copy.
     * If null, it is the original shade and has no "owner"
     */
    @Override
    public @Nullable Entity getOwner() {
        if (this.level() instanceof ServerLevel serverWorld && this.ownerUuid != null) {
            return serverWorld.getEntity(this.ownerUuid);
        }
        return null;
    }

    public enum AttackStates {
        IDLE, SPAWN, DEATH, BIG_SWIPES, GENERIC_CHARGE, AOE, DUPLICATE, THROW_MOONLIGHT, SHADOW_ORBS
    }

    public void setTargetPos(BlockPos pos) {
        this.entityData.set(POS, pos);
    }

    public BlockPos getTargetPos() {
        return this.entityData.get(POS);
    }

    @Override
    public void move(MoverType movementType, Vec3 movement) {
        super.move(movementType, movement);
        this.checkInsideBlocks();
    }

    @Override
    public void tick() {
        this.noPhysics = true;
        super.tick();
        this.noPhysics = false;
        this.setNoGravity(true);
        if (this.isCopy) {
            this.bossBar.setVisible(false);
            if (!this.healthUpdated) {
                this.setHealth((float) BossConfig.frenzied_shade_health / 4f);
                this.healthUpdated = true;
            }
            this.xpReward = 20;
        }
        if (this.getOwner() != null && !this.getOwner().isAlive()) {
            this.setDeath();
            this.setHealth(0f);
        }
    }

    @Override
    public SoundEvent getBossMusic() {
        return SoundRegistry.FRENZIED_SHADE_SONG;
    }

    @Override
    public boolean hasBossMusic() {
        return !this.isCopy;
    }

    @Override
    protected boolean shouldDropLoot() {
        return !this.isCopy();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.isSpawning()) {
            this.spawnTicks++;
            if (spawnTicks >= 40) {
                this.setAttackState(AttackStates.IDLE);
            }
        }
        for (int i = 0; i < 3; ++i) {
            this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D), 0.0D, 0.0D, 0.0D);
        }
        if (!this.isCopy && !this.hasDuplicated && this.getHealth() <= this.getMaxHealth() / 2.0F) {
            this.setAttackState(AttackStates.DUPLICATE);
            this.duplicateTicks++;
            if (this.duplicateTicks == 20) {
                CustomDeathHandler.deathExplosionEvent(this.level(), this.position(), SoundRegistry.NIGHTFALL_SPAWN_EVENT, ParticleTypes.LARGE_SMOKE, ParticleRegistry.NIGHTFALL_PARTICLE, ParticleRegistry.DARK_STAR);
                this.getNavigation().stop();
                for (int i = -1; i <= 1; i += 2) {
                    NightShade copy = new NightShade(EntityRegistry.NIGHT_SHADE, this.level());
                    copy.ownerUuid = this.getUUID();
                    copy.setCopy(true);
                    copy.setPosRaw(this.getX(), this.getY(), this.getZ());
                    copy.setDeltaMovement((float) i / 10f, (float) i / 10f, - (float) i / 10f);
                    copy.setSpawn();
                    copy.setTarget(this.getTarget());
                    level().addFreshEntity(copy);

                    NightShade copy2 = new NightShade(EntityRegistry.NIGHT_SHADE, this.level());
                    copy2.ownerUuid = this.getUUID();
                    copy2.setCopy(true);
                    copy2.setPosRaw(this.getX(), this.getY(), this.getZ());
                    copy2.setDeltaMovement(- (float) i / 10f, (float) i / 10f,  (float) i / 10f);
                    copy2.setSpawn();
                    copy2.setTarget(this.getTarget());
                    level().addFreshEntity(copy2);
                }
            }
            if (this.duplicateTicks >= 60) {
                this.hasDuplicated = true;
                this.setAttackState(AttackStates.IDLE);
            }
        }
    }

    public boolean isCopy() {
        return this.isCopy;
    }

    @Override
    public void setDeath() {
        this.setAttackState(AttackStates.DEATH);
    }

    @Override
    public int getTicksUntilDeath() {
        return 60;
    }

    @Override
    public int getDeathTicks() {
        return this.deathTicks;
    }

    @Override
    public void tickDeath() {
        this.deathTicks++;
        if (this.deathTicks % 30 == 0) {
            this.level().playSound(null, this.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, 1f, 1f);
        }
        if (this.deathTicks >= this.getTicksUntilDeath() && !this.level().isClientSide()) {
            if (this.isCopy) {
                this.level().broadcastEntityEvent(this, EntityEvent.POOF);
                this.remove(RemovalReason.KILLED);
                return;
            }
            this.level().broadcastEntityEvent(this, EntityEvent.POOF);
            CustomDeathHandler.deathExplosionEvent(this.level(), this.position(), SoundRegistry.DAWNBREAKER_EVENT, ParticleTypes.LARGE_SMOKE, ParticleRegistry.NIGHTFALL_PARTICLE, ParticleRegistry.DARK_STAR);
            this.remove(RemovalReason.KILLED);
        }
    }

    public void setAttackState(AttackStates state) {
        for (int i = 0; i < AttackStates.values().length; i++) {
            if (AttackStates.values()[i] == state) {
                this.entityData.set(ATTACK_STATE, i);
            }
        }
    }

    public AttackStates getAttackState() {
        return AttackStates.values()[this.entityData.get(ATTACK_STATE)];
    }

    public boolean getCharging() {
        return this.entityData.get(CHARGING);
    }
  
    public void setCharging(boolean charging) {
        this.entityData.set(CHARGING, charging);
    }

    @Override
    public boolean isSpawning() {
        return this.getAttackState().equals(AttackStates.SPAWN);
    }
  
    public void setSpawn() {
        this.setAttackState(AttackStates.SPAWN);
    }

    class ShadeMoveControl extends MoveControl {
        public ShadeMoveControl(NightShade owner) {
           super(owner);
        }
  
        public void tick() {
           if (this.operation == Operation.MOVE_TO) {
              Vec3 vec3d = new Vec3(this.wantedX - NightShade.this.getX(), this.wantedY - NightShade.this.getY(), this.wantedZ - NightShade.this.getZ());
              double d = vec3d.length();
              if (d < NightShade.this.getBoundingBox().getSize()) {
                 this.operation = Operation.WAIT;
                 NightShade.this.setDeltaMovement(NightShade.this.getDeltaMovement().scale(0.5D));
              } else {
                 NightShade.this.setDeltaMovement(NightShade.this.getDeltaMovement().add(vec3d.scale(this.speedModifier * 0.05D / d)));
                 if (NightShade.this.getTarget() == null) {
                    Vec3 vec3d2 = NightShade.this.getDeltaMovement();
                    NightShade.this.setYRot(-((float)Mth.atan2(vec3d2.x, vec3d2.z)) * 57.295776F);
                 } else {
                    double e = NightShade.this.getTarget().getX() - NightShade.this.getX();
                    double f = NightShade.this.getTarget().getZ() - NightShade.this.getZ();
                    NightShade.this.setYRot(-((float)Mth.atan2(e, f)) * 57.295776F);
                 }
                  NightShade.this.yBodyRot = NightShade.this.getYRot();
              }
  
           }
        }
    }

    class Emerge extends Goal {
        @Override
        public boolean canUse() {
            return NightShade.this.getTarget() == null;
        }

        @Override
        public void tick() {
            if (NightShade.this.getTarget() == null && this.isInsideWall()) {
                NightShade.this.setDeltaMovement(0, 0.1f, 0);
            }
        }

        private boolean isInsideWall() {
            float f = NightShade.this.getDimensions(Pose.STANDING).width() * 0.8f;
            AABB box = AABB.ofSize(NightShade.this.getEyePosition(), f, 1.0E-6, f);
            return BlockPos.betweenClosedStream(box).anyMatch(pos -> {
                BlockState blockState = NightShade.this.level().getBlockState(pos);
                return !blockState.isAir() && blockState.isSuffocating(NightShade.this.level(), pos) && Shapes.joinIsNotEmpty(blockState.getCollisionShape(NightShade.this.level(), pos).move(pos.getX(), pos.getY(), pos.getZ()), Shapes.create(box), BooleanOp.AND);
            });
        }
    }

    private PlayState predicate(AnimationState<?> state) {
        if (this.isDeadOrDying()) {
            state.getController().setAnimation(RawAnimation.begin().then("death", Animation.LoopType.HOLD_ON_LAST_FRAME));
        }
        switch (this.getAttackState()) {
            case IDLE -> state.getController().setAnimation(RawAnimation.begin().then("idle", Animation.LoopType.LOOP));
            case SPAWN -> state.getController().setAnimation(RawAnimation.begin().then("spawn", Animation.LoopType.HOLD_ON_LAST_FRAME));
            case DEATH -> state.getController().setAnimation(RawAnimation.begin().then("death", Animation.LoopType.HOLD_ON_LAST_FRAME));
            case BIG_SWIPES -> state.getController().setAnimation(RawAnimation.begin().then("big_swipes", Animation.LoopType.HOLD_ON_LAST_FRAME));
            case GENERIC_CHARGE -> state.getController().setAnimation(RawAnimation.begin().then("charge", Animation.LoopType.HOLD_ON_LAST_FRAME));
            case AOE -> state.getController().setAnimation(RawAnimation.begin().then("aoe", Animation.LoopType.HOLD_ON_LAST_FRAME));
            case DUPLICATE -> state.getController().setAnimation(RawAnimation.begin().then("duplicate", Animation.LoopType.HOLD_ON_LAST_FRAME));
            case THROW_MOONLIGHT -> state.getController().setAnimation(RawAnimation.begin().then("throw_moonlight", Animation.LoopType.HOLD_ON_LAST_FRAME));
            case SHADOW_ORBS -> state.getController().setAnimation(RawAnimation.begin().then("shadow_orbs", Animation.LoopType.HOLD_ON_LAST_FRAME));
        }
        return PlayState.CONTINUE;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }

    public void setCopy(boolean bl) {
        this.isCopy = bl;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putBoolean("is_copy", this.isCopy);
        nbt.putBoolean("has_duplicated", this.hasDuplicated);
        nbt.putBoolean("has_health_updated", this.healthUpdated);
        if (this.ownerUuid != null) {
            nbt.putUUID("original_shade", ownerUuid);
        }
    }

    @Override
    public int getXp() {
        return (int) BossConfig.frenzied_shade_xp;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("has_duplicated")) {
            this.hasDuplicated = nbt.getBoolean("has_duplicated");
        }
        if (nbt.contains("original_shade")) {
            this.ownerUuid = nbt.getUUID("original_shade");
        }
        if (nbt.contains("is_copy")) this.isCopy = nbt.getBoolean("is_copy");
        if (nbt.contains("has_health_updated")) this.healthUpdated = nbt.getBoolean("has_health_updated");
    }

    @Override
    public boolean fireImmune() {
        return BossConfig.frenzied_shade_is_fire_immune;
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return BossConfig.frenzied_shade_has_inverted_heal_and_harm;
    }

    @Override
    public String[] getBlacklistedStatusEffects() {
        return BossConfig.frenzied_shade_status_effect_blacklist;
    }

    @Override
    public boolean canDisableShield() {
        return BossConfig.frenzied_shade_disables_shields;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    protected SoundEvent getAmbientSound() {
        return SoundRegistry.NIGHT_SHADE_IDLE_EVENT;
    }
  
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundRegistry.NIGHT_SHADE_DAMAGE_EVENT;
    }
  
    protected SoundEvent getDeathSound() {
        return SoundRegistry.NIGHT_SHADE_DEATH_EVENT;
    }
}
