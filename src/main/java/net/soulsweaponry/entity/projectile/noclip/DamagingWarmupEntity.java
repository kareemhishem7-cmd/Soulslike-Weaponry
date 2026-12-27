package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.entity.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.List;
import java.util.function.BiConsumer;

public abstract class DamagingWarmupEntity extends NoClipWarmupEntity {

    private boolean startedAttack;
    private int ticksLeft = 20;
    private static final EntityDataAccessor<Boolean> EMERGE = SynchedEntityData.defineId(DamagingWarmupEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> PARTICLE_MOD = SynchedEntityData.defineId(DamagingWarmupEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> EVENT_ID = SynchedEntityData.defineId(DamagingWarmupEntity.class, EntityDataSerializers.INT);
    private DamagingWarmupEntityEvents.OtherAttributes otherAttributes = new DamagingWarmupEntityEvents.OtherAttributes();

    public DamagingWarmupEntity(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
        this.ticksLeft = this.getMaxTicks();
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            this.reduceWarmup(1);
            if (this.getWarmup() < 0) {
                if (this.getWarmup() == -7) {
                    this.setEmerge(true);
                    List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.2D));
                    for (LivingEntity livingEntity : list) {
                        if (!livingEntity.isAlive() || livingEntity.isInvulnerable()) {
                            continue;
                        }
                        if (this.getOwner() != null && (livingEntity.isAlliedTo(this.getOwner()) || this.ownedBy(livingEntity))) {
                            continue;
                        }
                        boolean wasHit;
                        if (this.getOwner() instanceof LivingEntity owner) {
                            wasHit = livingEntity.hurt(this.level().damageSources().mobProjectile(this, owner),
                                    (float) this.getBaseDamage() + this.getBonusDamage(livingEntity));
                        } else {
                            wasHit = livingEntity.hurt(this.level().damageSources().mobProjectile(this, null),
                                    (float) this.getBaseDamage() + this.getBonusDamage(livingEntity));
                        }
                        this.applyDamageEffects(wasHit, livingEntity);
                    }
                    this.onTrigger();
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

    /**
     * Is by default 20. Override this to make the entities last longer so any animations can finish.
     */
    public int getMaxTicks() {
        return 20;
    }

    @Override
    public void handleEntityEvent(byte status) {
        super.handleEntityEvent(status);
        if (status == EntityEvent.START_ATTACKING) {
            if (!this.isSilent()) {
                this.handleSoundStatus(status);
            }
        }
    }

    public void setEmerge(boolean bl) {
        this.entityData.set(EMERGE, bl);
    }

    /**
     * Data-tracked boolean set to true at the same time as damaging effects are triggered.
     */
    public boolean getEmerge() {
        return this.entityData.get(EMERGE);
    }

    public void setParticleAmountMod(float particleMod) {
        this.entityData.set(PARTICLE_MOD, particleMod);
    }

    public float getParticleAmountMod() {
        return this.entityData.get(PARTICLE_MOD);
    }

    /**
     * Set the event id that can be used in the {@link DamagingWarmupEntityEvents#EVENTS} map to get the consumer/actual logic to the event.
     */
    public void setEventId(int eventId) {
        this.entityData.set(EVENT_ID, eventId);
    }

    /**
     * Get the event id that can be used in the {@link DamagingWarmupEntityEvents#EVENTS} map to get the consumer/actual logic to the event.
     */
    public int getEventId() {
        return this.entityData.get(EVENT_ID);
    }

    /**
     * Used in the {@link DamagingWarmupEntityEvents#EVENTS} {@link BiConsumer} to give additional values to the stuff the event does, like for example
     * providing damage and radius values to the {@link MoltenMetal} entities spawned in the {@link DamagingWarmupEntityEvents#SPAWN_MOLTEN_METAL}
     * event without relying on the original {@link DamagingWarmupEntity}
     */
    public void setOtherAttributes(DamagingWarmupEntityEvents.OtherAttributes otherAttributes) {
        this.otherAttributes = otherAttributes;
    }

    /**
     * Used in the {@link DamagingWarmupEntityEvents#EVENTS} {@link BiConsumer} to give additional values to the stuff the event does, like for example
     * providing damage and radius values to the {@link MoltenMetal} entities spawned in the {@link DamagingWarmupEntityEvents#SPAWN_MOLTEN_METAL}
     * event without relying on the original {@link DamagingWarmupEntity}
     */
    public DamagingWarmupEntityEvents.OtherAttributes getOtherAttributes() {
        return otherAttributes;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(EMERGE, false);
        builder.define(PARTICLE_MOD, 1f);
        builder.define(EVENT_ID, -1);
    }

    /**
     * Trigger custom sounds when damaging effects are applied.
     */
    public abstract void handleSoundStatus(byte status);

    /**
     * Apply other effects such as knockup or status effects at the same time as damaging effects are triggered.
     */
    public abstract void applyDamageEffects(boolean wasHit, LivingEntity target);

    /**
     * Called on server side at the same time as damaging effects are triggered.
     */
    public void onTrigger() {
        BiConsumer<DamagingWarmupEntity, DamagingWarmupEntityEvents.OtherAttributes> consumer = DamagingWarmupEntityEvents.EVENTS.get(this.getEventId());
        if (consumer != null) {
            consumer.accept(this, this.otherAttributes);
        }
    }

    /**
     * Override this if additional damage should be added based on the target, for example if it is undead.
     */
    public float getBonusDamage(LivingEntity target) {
        return 0f;
    }

    /**
     * Can be used to spawn particles upwards initially, override this to add own values to modify particle spread.
     */
    public Vec3 getParticleVec() {
        return new Vec3(1.2f, 0.34f, 1.2f);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("ParticleModifier")) {
            this.setParticleAmountMod(nbt.getFloat("ParticleModifier"));
        }
        if (nbt.contains("EventId")) {
            this.setEventId(nbt.getInt("EventId"));
        }
        this.otherAttributes = DamagingWarmupEntityEvents.OtherAttributes.getInstanceFromNbt(nbt);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putFloat("ParticleModifier", this.getParticleAmountMod());
        nbt.putInt("EventId", this.getEventId());
        this.otherAttributes.writeCustomDataToNbt(nbt);
    }
}
