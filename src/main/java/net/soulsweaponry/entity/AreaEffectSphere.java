package net.soulsweaponry.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.entity.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.soulsweaponry.registry.EntityRegistry;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class AreaEffectSphere extends Entity implements TraceableEntity {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(AreaEffectSphere.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PARTICLE_COUNT_MODIFIER = SynchedEntityData.defineId(AreaEffectSphere.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> WAITING = SynchedEntityData.defineId(AreaEffectSphere.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<ParticleOptions> PARTICLE_ID = SynchedEntityData.defineId(AreaEffectSphere.class, EntityDataSerializers.PARTICLE);
    private final List<MobEffectInstance> effects;
    private final Map<Entity, Integer> affectedEntities;
    private int duration;
    private int waitTime;
    private int reapplicationDelay;
    private int durationOnUse;
    private float radiusOnUse;
    private float radiusGrowth;
    @Nullable
    private LivingEntity owner;
    @Nullable
    private UUID ownerUuid;

    public AreaEffectSphere(EntityType<?> type, Level world) {
        super(type, world);
        this.effects = Lists.newArrayList();
        this.affectedEntities = Maps.newHashMap();
        this.duration = 600;
        this.waitTime = 20;
        this.reapplicationDelay = 20;
        this.noPhysics = true;
    }

    public AreaEffectSphere(Level world, double x, double y, double z) {
        this(EntityRegistry.AREA_EFFECT_SPHERE, world);
        this.setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(RADIUS, 3f);
        builder.define(PARTICLE_COUNT_MODIFIER, 6.7f);
        builder.define(WAITING, false);
        builder.define(PARTICLE_ID, ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, -1));
    }

    public void setRadius(float radius) {
        if (!this.level().isClientSide) {
            this.getEntityData().set(RADIUS, Mth.clamp(radius, 0.0F, 32.0F));
        }
    }

    public void refreshDimensions() {
        double d = this.getX();
        double e = this.getY();
        double f = this.getZ();
        super.refreshDimensions();
        this.setPos(d, e, f);
    }

    public float getRadius() {
        return this.getEntityData().get(RADIUS);
    }

    public void addEffect(MobEffectInstance effect) {
        this.effects.add(effect);
    }

    public ParticleOptions getParticleType() {
        return this.getEntityData().get(PARTICLE_ID);
    }

    public void setParticleType(ParticleOptions particle) {
        this.getEntityData().set(PARTICLE_ID, particle);
    }

    protected void setWaiting(boolean waiting) {
        this.getEntityData().set(WAITING, waiting);
    }

    public boolean isWaiting() {
        return this.getEntityData().get(WAITING);
    }

    public int getDuration() {
        return this.duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public float getParticleAmountModifier() {
        return this.getEntityData().get(PARTICLE_COUNT_MODIFIER);
    }

    /**
     * Normally at 6.7. The total particle amount scales with radius, so this modifies the amount of them.
     */
    public void setParticleAmountModifier(float modifier) {
        this.getEntityData().set(PARTICLE_COUNT_MODIFIER, modifier);
    }

    public void tick() {
        super.tick();
        boolean bl = this.isWaiting();
        float f = this.getRadius();
        if (this.level().isClientSide) {
            if (bl && this.random.nextBoolean()) {
                return;
            }
            int points = Mth.floor(this.getRadius() * this.getParticleAmountModifier());
            randomParticleBox(this.level(), this.getX(), this.getY() + this.getBbHeight()/2f, this.getZ(), points, this.getRadius() * 1.25f, this.getParticleType(), this.random);
        } else {
            if (this.tickCount >= this.waitTime + this.duration) {
                this.discard();
                return;
            }

            boolean bl2 = this.tickCount < this.waitTime;
            if (bl != bl2) {
                this.setWaiting(bl2);
            }

            if (bl2) {
                return;
            }

            if (this.radiusGrowth != 0.0F) {
                f += this.radiusGrowth;
                if (f < 0.5F) {
                    this.discard();
                    return;
                }
                this.setRadius(f);
            }

            if (this.tickCount % 5 == 0) {
                this.affectedEntities.entrySet().removeIf((entry) -> this.tickCount >= entry.getValue());
                List<MobEffectInstance> list = Lists.newArrayList();
                list.addAll(this.effects);
                if (list.isEmpty()) {
                    this.affectedEntities.clear();
                } else {
                    List<LivingEntity> list2 = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox());
                    if (!list2.isEmpty()) {
                        Iterator<LivingEntity> var27 = list2.iterator();

                        while(true) {
                            double s;
                            LivingEntity livingEntity;
                            do {
                                do {
                                    do {
                                        if (!var27.hasNext()) {
                                            return;
                                        }
                                        livingEntity = var27.next();
                                    } while(this.affectedEntities.containsKey(livingEntity));
                                } while(!livingEntity.isAffectedByPotions());

                                double q = livingEntity.getX() - this.getX();
                                double r = livingEntity.getZ() - this.getZ();
                                s = q * q + r * r;
                            } while(!(s <= (double)(f * f)));

                            this.affectedEntities.put(livingEntity, this.tickCount + this.reapplicationDelay);

                            for (MobEffectInstance statusEffectInstance2 : list) {
                                if (statusEffectInstance2.getEffect().value().isInstantenous()) {
                                    statusEffectInstance2.getEffect().value().applyInstantenousEffect(this, this.getOwner(), livingEntity, statusEffectInstance2.getAmplifier(), 0.5);
                                } else {
                                    livingEntity.addEffect(new MobEffectInstance(statusEffectInstance2), this);
                                }
                            }

                            if (this.radiusOnUse != 0.0F) {
                                f += this.radiusOnUse;
                                if (f < 0.5F) {
                                    this.discard();
                                    return;
                                }

                                this.setRadius(f);
                            }

                            if (this.durationOnUse != 0) {
                                this.duration += this.durationOnUse;
                                if (this.duration <= 0) {
                                    this.discard();
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static void randomParticleBox(Level world, double x, double y, double z, double points, float sizeModifier, ParticleOptions particle, RandomSource random) {
        double phi = Math.PI * (3. - Math.sqrt(5.));
        for (int i = 0; i < points; i++) {
            double velocityY = 1 - (i/(points - 1)) * 2;
            double radius = Math.sqrt(1 - velocityY*velocityY);
            double theta = phi * i;
            double velocityX = Math.cos(theta) * radius;
            double velocityZ = Math.sin(theta) * radius;
            world.addParticle(particle, true, x + velocityX*sizeModifier + random.nextGaussian(),
                    y + velocityY*sizeModifier + random.nextGaussian(), z + velocityZ*sizeModifier + random.nextGaussian(),
                    0, 0, 0);
        }
    }

    public float getRadiusOnUse() {
        return this.radiusOnUse;
    }

    public void setRadiusOnUse(float radiusOnUse) {
        this.radiusOnUse = radiusOnUse;
    }

    public float getRadiusGrowth() {
        return this.radiusGrowth;
    }

    public void setRadiusGrowth(float radiusGrowth) {
        this.radiusGrowth = radiusGrowth;
    }

    public int getDurationOnUse() {
        return this.durationOnUse;
    }

    public void setDurationOnUse(int durationOnUse) {
        this.durationOnUse = durationOnUse;
    }

    public int getWaitTime() {
        return this.waitTime;
    }

    public void setWaitTime(int waitTime) {
        this.waitTime = waitTime;
    }

    public void setOwner(@Nullable LivingEntity owner) {
        this.owner = owner;
        this.ownerUuid = owner == null ? null : owner.getUUID();
    }

    @Nullable
    public LivingEntity getOwner() {
        if (this.owner == null && this.ownerUuid != null && this.level() instanceof ServerLevel) {
            Entity entity = ((ServerLevel)this.level()).getEntity(this.ownerUuid);
            if (entity instanceof LivingEntity) {
                this.owner = (LivingEntity)entity;
            }
        }
        return this.owner;
    }

    protected void readAdditionalSaveData(CompoundTag nbt) {
        this.tickCount = nbt.getInt("Age");
        this.duration = nbt.getInt("Duration");
        this.waitTime = nbt.getInt("WaitTime");
        this.reapplicationDelay = nbt.getInt("ReapplicationDelay");
        this.durationOnUse = nbt.getInt("DurationOnUse");
        this.radiusOnUse = nbt.getFloat("RadiusOnUse");
        this.radiusGrowth = nbt.getFloat("RadiusPerTick");
        this.setRadius(nbt.getFloat("Radius"));
        this.setParticleAmountModifier(nbt.getFloat("ParticleAmountMod"));
        if (nbt.hasUUID("Owner")) {
            this.ownerUuid = nbt.getUUID("Owner");
        }
        RegistryOps<Tag> registryOps = this.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        if (nbt.contains("Particle", Tag.TAG_COMPOUND)) {
            ParticleTypes.CODEC
                    .parse(registryOps, nbt.get("Particle"))
                    .resultOrPartial(string -> LOGGER.warn("Failed to parse area effect cloud particle options: '{}'", string))
                    .ifPresent(this::setParticleType);
        }
        if (nbt.contains("Effects", 9)) {
            ListTag nbtList = nbt.getList("Effects", 10);
            this.effects.clear();

            for(int i = 0; i < nbtList.size(); ++i) {
                MobEffectInstance statusEffectInstance = MobEffectInstance.load(nbtList.getCompound(i));
                if (statusEffectInstance != null) {
                    this.addEffect(statusEffectInstance);
                }
            }
        }
    }

    protected void addAdditionalSaveData(CompoundTag nbt) {
        nbt.putInt("Age", this.tickCount);
        nbt.putInt("Duration", this.duration);
        nbt.putInt("WaitTime", this.waitTime);
        nbt.putInt("ReapplicationDelay", this.reapplicationDelay);
        nbt.putInt("DurationOnUse", this.durationOnUse);
        nbt.putFloat("RadiusOnUse", this.radiusOnUse);
        nbt.putFloat("RadiusPerTick", this.radiusGrowth);
        nbt.putFloat("Radius", this.getRadius());
        nbt.putFloat("ParticleAmountMod", this.getParticleAmountModifier());
        RegistryOps<Tag> registryOps = this.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        nbt.put("Particle", ParticleTypes.CODEC.encodeStart(registryOps, this.getParticleType()).getOrThrow());
        if (this.ownerUuid != null) {
            nbt.putUUID("Owner", this.ownerUuid);
        }
        if (!this.effects.isEmpty()) {
            ListTag nbtList = new ListTag();
            for (MobEffectInstance statusEffectInstance : this.effects) {
                nbtList.add(statusEffectInstance.save());
            }
            nbt.put("Effects", nbtList);
        }
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        if (RADIUS.equals(data)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(data);
    }

    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(this.getRadius() * 2.0F, this.getRadius() * 2.0F);
    }
}
