package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.UUID;

/**
 * NOTE: Geckolib can't seem to render animations uniquely/distinctively from each other unless the entity extends
 * MobEntity or LivingEntity. If this class only extends Entity, it will render each entity in minecraft with
 * conflicting animations (trying to play different animations for each entity). <p></p>
 * Why this is the case? No clue and well, the only thing I care about is whether this works or not, so I've got no
 * reason to look for an answer or fix either.
 * <p></p>
 * TODO: This was fixed in the newest geckolib version this mod now uses, so this can be rewritten to a projectile class again
 */
public class NightsEdge extends PathfinderMob implements TraceableEntity, GeoEntity {

    @Nullable
    private LivingEntity owner;
    @Nullable
    private UUID ownerUuid;
    private int warmup;
    public int maxTicks = 15;
    private int ticksLeft = maxTicks;
    private float damage = 15f;
    private boolean startedAttack;
    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private static final EntityDataAccessor<Boolean> EMERGE = SynchedEntityData.defineId(NightsEdge.class, EntityDataSerializers.BOOLEAN);

    public NightsEdge(EntityType<? extends NightsEdge> type, Level world) {
        super(type, world);
        this.noPhysics = true;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    public void setWarmup(int warmup) {
        this.warmup = warmup;
    }

    public int getWarmup() {
        return this.warmup;
    }

    /**
     * Filler attributes that must exist due to this being a MobEntity class.
     * @return Filler attributes
     */
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 120D)
                .add(Attributes.MAX_HEALTH, 20)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 20.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 10.0D)
                .add(Attributes.ARMOR, 10D)
                .add(Attributes.FLYING_SPEED, 0.8D);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            this.setWarmup(this.getWarmup() - 1);
            if (this.getWarmup() < 0) {
                this.setEmerge(true);
                if (this.getWarmup() == -7) {
                    List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.2D));
                    for (LivingEntity livingEntity : list) {
                        this.damage(livingEntity);
                    }
                }
                if (!this.startedAttack) {
                    this.level().broadcastEntityEvent(this, EntityEvent.START_ATTACKING);
                    this.startedAttack = true;
                }
                if (--this.ticksLeft < 0) {
                    this.discard();
                }
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    private void damage(LivingEntity target) {
        LivingEntity livingEntity = this.getOwner();
        if (target.isAlive() && !target.isInvulnerable() && target != livingEntity) {
            if (livingEntity == null) {
                if (target.hurt(this.damageSources().magic(), this.getDamage())) {
                    target.push(0, 0.5f, 0);
                }
            } else {
                if (!livingEntity.isAlliedTo(target)) {
                    if (target.hurt(this.damageSources().indirectMagic(this, livingEntity), this.getDamage())) {
                        target.push(0, 0.5f, 0);
                    }
                }
            }
        }
    }

    @Override
    public void handleEntityEvent(byte status) {
        super.handleEntityEvent(status);
        if (status == EntityEvent.START_ATTACKING) {
            if (!this.isSilent()) {
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.EVOKER_FANGS_ATTACK, this.getSoundSource(), 1.0f, this.random.nextFloat() * 0.2f + 0.85f, false);
            }
        }
    }

    private float getDamage() {
        return this.damage;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(EMERGE, false);
    }

    private void setEmerge(boolean bl) {
        this.entityData.set(EMERGE, bl);
    }

    private boolean getEmerge() {
        return this.entityData.get(EMERGE);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("Warmup")) {
            this.warmup = nbt.getInt("Warmup");
        }
        if (nbt.hasUUID("Owner")) {
            this.ownerUuid = nbt.getUUID("Owner");
        }
        if (nbt.contains("Damage")) {
            this.damage = nbt.getFloat("Damage");
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("Warmup", this.warmup);
        nbt.putFloat("Damage", this.damage);
        if (this.ownerUuid != null) {
            nbt.putUUID("Owner", this.ownerUuid);
        }
    }

    @Override
    @Nullable
    public LivingEntity getOwner() {
        Entity entity;
        if (this.owner == null && this.ownerUuid != null && this.level() instanceof ServerLevel && (entity = ((ServerLevel)this.level()).getEntity(this.ownerUuid)) instanceof LivingEntity) {
            this.owner = (LivingEntity)entity;
        }
        return this.owner;
    }

    public void setOwner(@Nullable LivingEntity owner) {
        this.owner = owner;
        this.ownerUuid = owner == null ? null : owner.getUUID();
    }

    private PlayState idle(AnimationState<?> state) {
        if (this.getEmerge()) {
            state.getController().setAnimation(RawAnimation.begin().then("emerge", Animation.LoopType.HOLD_ON_LAST_FRAME));
        } else {
            state.getController().setAnimation(RawAnimation.begin().then("idle", Animation.LoopType.LOOP));
        }
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>(this, "idle", 0, this::idle));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.factory;
    }
}
