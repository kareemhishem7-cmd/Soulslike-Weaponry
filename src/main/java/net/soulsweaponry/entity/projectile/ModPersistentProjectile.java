package net.soulsweaponry.entity.projectile;

import com.mojang.logging.LogUtils;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.registry.ParticleRegistry;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Parent class containing common variables & fields that may be used by the child, such as
 * particles, bounding box size, max age, etc.
 */
public abstract class ModPersistentProjectile extends AbstractArrow {

    // NB: Variables that are used client side (i.e. particle types, particle count, etc.) NEED to be data tracked! maxAge is used server side only so that's fine
    private static final Logger LOGGER = LogUtils.getLogger();
    private boolean allowArrowSticking;
    private DamageSource damageSource = null;
    private static final EntityDataAccessor<Float> WIDTH = SynchedEntityData.defineId(ModPersistentProjectile.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HEIGHT = SynchedEntityData.defineId(ModPersistentProjectile.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DESPAWN_PARTICLE_COUNT = SynchedEntityData.defineId(ModPersistentProjectile.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> TRAIL_PARTICLE_COUNT = SynchedEntityData.defineId(ModPersistentProjectile.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> AREA_PARTICLE_COUNT = SynchedEntityData.defineId(ModPersistentProjectile.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Float> DESPAWN_PARTICLE_EXPANSION = SynchedEntityData.defineId(ModPersistentProjectile.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<ParticleOptions> DESPAWN_PARTICLE = SynchedEntityData.defineId(ModPersistentProjectile.class, EntityDataSerializers.PARTICLE);
    private static final EntityDataAccessor<ParticleOptions> TRAIL_PARTICLE = SynchedEntityData.defineId(ModPersistentProjectile.class, EntityDataSerializers.PARTICLE);
    private static final EntityDataAccessor<ParticleOptions> AREA_PARTICLE = SynchedEntityData.defineId(ModPersistentProjectile.class, EntityDataSerializers.PARTICLE);
    private static final EntityDataAccessor<Integer> MAX_AGE = SynchedEntityData.defineId(ModPersistentProjectile.class, EntityDataSerializers.INT);

    public ModPersistentProjectile(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
        this.setBoundingBoxWidth(entityType.getDimensions().width());
        this.setBoundingBoxHeight(entityType.getDimensions().height());
    }

    public ModPersistentProjectile(EntityType<? extends AbstractArrow> type, LivingEntity owner, Level world, ItemStack projectileStack, @Nullable ItemStack weapon) {
        super(type, owner, world, projectileStack, weapon);
        this.setBoundingBoxWidth(type.getDimensions().width());
        this.setBoundingBoxHeight(type.getDimensions().height());
    }

    public ModPersistentProjectile(EntityType<? extends AbstractArrow> type, double x, double y, double z, Level world, ItemStack projectileStack, @Nullable ItemStack weapon) {
        super(type, x, y, z, world, projectileStack, weapon);
        this.setBoundingBoxWidth(type.getDimensions().width());
        this.setBoundingBoxHeight(type.getDimensions().height());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WIDTH, 1.85f);
        builder.define(HEIGHT, 1.85f);
        builder.define(DESPAWN_PARTICLE_COUNT, 75);
        builder.define(TRAIL_PARTICLE_COUNT, (byte) 4);
        builder.define(AREA_PARTICLE_COUNT, (byte) 0);
        builder.define(DESPAWN_PARTICLE_EXPANSION, 0.125f);
        builder.define(DESPAWN_PARTICLE, ParticleTypes.SOUL_FIRE_FLAME);
        builder.define(TRAIL_PARTICLE, ParticleTypes.GLOW);
        builder.define(AREA_PARTICLE, ParticleRegistry.NIGHTFALL_PARTICLE);
        builder.define(MAX_AGE, 0);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        if (WIDTH.equals(data) || HEIGHT.equals(data)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(data);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(this.getBoundingBoxWidth(), this.getBoundingBoxHeight());
    }

    @Override
    public void refreshDimensions() {
        double d = this.getX();
        double e = this.getY();
        double f = this.getZ();
        super.refreshDimensions();
        this.setPos(d, e, f);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("BoundingBoxWidth")) {
            this.setBoundingBoxWidth(nbt.getFloat("BoundingBoxWidth"));
        }
        if (nbt.contains("BoundingBoxHeight")) {
            this.setBoundingBoxHeight(nbt.getFloat("BoundingBoxHeight"));
        }
        if (nbt.contains("MaxAge")) {
            this.setMaxAge(nbt.getInt("MaxAge"));
        }

        RegistryOps<Tag> registryOps = this.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        if (nbt.contains("AreaParticle", Tag.TAG_COMPOUND)) {
            ParticleTypes.CODEC
                    .parse(registryOps, nbt.get("AreaParticle"))
                    .resultOrPartial(string -> LOGGER.warn("Failed to parse soulsweapons projectile AreaParticle options: '{}'", string))
                    .ifPresent(this::setAreaParticle);
        }
        if (nbt.contains("TrailParticle", Tag.TAG_COMPOUND)) {
            ParticleTypes.CODEC
                    .parse(registryOps, nbt.get("TrailParticle"))
                    .resultOrPartial(string -> LOGGER.warn("Failed to parse soulsweapons projectile TrailParticle options: '{}'", string))
                    .ifPresent(this::setTrailParticle);
        }
        if (nbt.contains("DespawnParticle", Tag.TAG_COMPOUND)) {
            ParticleTypes.CODEC
                    .parse(registryOps, nbt.get("DespawnParticle"))
                    .resultOrPartial(string -> LOGGER.warn("Failed to parse soulsweapons projectile DespawnParticle options: '{}'", string))
                    .ifPresent(this::setDespawnParticle);
        }
        if (nbt.contains("AreaParticleCount")) {
            this.setAreaParticleCount(nbt.getByte("AreaParticleCount"));
        }
        if (nbt.contains("TrailParticleCount")) {
            this.setTrailParticleCount(nbt.getByte("TrailParticleCount"));
        }
        if (nbt.contains("DespawnParticleCount")) {
            this.setDespawnParticleCount(nbt.getInt("DespawnParticleCount"));
        }
        if (nbt.contains("DespawnParticleExpansion")) {
            this.setDespawnParticleExpansion(nbt.getFloat("DespawnParticleExpansion"));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putFloat("BoundingBoxWidth", this.getBoundingBoxWidth());
        nbt.putFloat("BoundingBoxHeight", this.getBoundingBoxHeight());
        nbt.putInt("MaxAge", this.getMaxAge());
        RegistryOps<Tag> registryOps = this.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        nbt.put("AreaParticle", ParticleTypes.CODEC.encodeStart(registryOps, this.getAreaParticle()).getOrThrow());
        nbt.put("TrailParticle", ParticleTypes.CODEC.encodeStart(registryOps, this.getTrailParticle()).getOrThrow());
        nbt.put("DespawnParticle", ParticleTypes.CODEC.encodeStart(registryOps, this.getDespawnParticle()).getOrThrow());
        nbt.putByte("AreaParticleCount", this.getAreaParticleCount());
        nbt.putByte("TrailParticleCount", this.getTrailParticleCount());
        nbt.putInt("DespawnParticleCount", this.getDespawnParticleCount());
        nbt.putFloat("DespawnParticleExpansion", this.getDespawnParticleExpansion());
    }

    public void setRadius(float radius) {
        this.entityData.set(WIDTH, radius);
        this.entityData.set(HEIGHT, radius);
    }

    public float getBoundingBoxWidth() {
        return this.entityData.get(WIDTH);
    }

    public float getBoundingBoxHeight() {
        return this.entityData.get(HEIGHT);
    }

    public void setBoundingBoxWidth(float width) {
        this.entityData.set(WIDTH, width);
    }

    public void setBoundingBoxHeight(float height) {
        this.entityData.set(HEIGHT, height);
    }

    public float getRadius() {
        return Math.max(this.getBoundingBoxWidth(), this.getBoundingBoxHeight());
    }

    public int getMaxAge() {
        return this.entityData.get(MAX_AGE);
    }

    public void setMaxAge(int maxAge) {
        this.entityData.set(MAX_AGE, maxAge);
    }

    public byte getAreaParticleCount() {
        return this.entityData.get(AREA_PARTICLE_COUNT);
    }

    /**
     * @param areaParticleCount max 127 particles
     */
    public void setAreaParticleCount(byte areaParticleCount) {
        this.entityData.set(AREA_PARTICLE_COUNT, areaParticleCount);
    }

    /**
     * Particle to be spawned around the entity continuously
     */
    public ParticleOptions getAreaParticle() {
        return this.entityData.get(AREA_PARTICLE);
    }

    /**
     * Particle to be spawned around the entity continuously
     */
    public void setAreaParticle(ParticleOptions areaParticle) {
        this.entityData.set(AREA_PARTICLE, areaParticle);
    }

    public byte getTrailParticleCount() {
        return this.entityData.get(TRAIL_PARTICLE_COUNT);
    }

    /**
     * @param trailParticleCount max 127 particles
     */
    public void setTrailParticleCount(byte trailParticleCount) {
        this.entityData.set(TRAIL_PARTICLE_COUNT, trailParticleCount);
    }

    /**
     * Particle to be spawned behind the entity as it flies
     */
    public ParticleOptions getTrailParticle() {
        return this.entityData.get(TRAIL_PARTICLE);
    }

    /**
     * Particle to be spawned behind the entity as it flies
     */
    public void setTrailParticle(ParticleOptions trailParticle) {
        this.entityData.set(TRAIL_PARTICLE, trailParticle);
    }

    public int getDespawnParticleCount() {
        return this.entityData.get(DESPAWN_PARTICLE_COUNT);
    }

    public void setDespawnParticleCount(int despawnParticleCount) {
        this.entityData.set(DESPAWN_PARTICLE_COUNT, despawnParticleCount);
    }

    /**
     * Particle to be spawned as the entity despawns
     */
    public ParticleOptions getDespawnParticle() {
        return this.entityData.get(DESPAWN_PARTICLE);
    }

    /**
     * Particle to be spawned as the entity despawns
     */
    public void setDespawnParticle(ParticleOptions despawnParticle) {
        this.entityData.set(DESPAWN_PARTICLE, despawnParticle);
    }

    /**
     * Modifier that can be used to increase the expansion of the particle spread as the entity despawns, like expand the particle explosion that may appear
     */
    public float getDespawnParticleExpansion() {
        return this.entityData.get(DESPAWN_PARTICLE_EXPANSION);
    }

    /**
     * Modifier that can be used to increase the expansion of the particle spread as the entity despawns, like expand the particle explosion that may appear
     */
    public void setDespawnParticleExpansion(float despawnParticleExpansion) {
        this.entityData.set(DESPAWN_PARTICLE_EXPANSION, despawnParticleExpansion);
    }

    /**
     * @return Whether arrows should be visually stuck to the player when this projectile lands
     */
    public boolean shouldAllowArrowSticking() {
        return this.allowArrowSticking;
    }

    public void setAllowArrowSticking(boolean allowArrowSticking) {
        this.allowArrowSticking = allowArrowSticking;
    }

    public void setCustomDamageSource(DamageSource damageSource) {
        this.damageSource = damageSource;
    }

    @Nullable
    public DamageSource getCustomDamageSource() {
        return this.damageSource;
    }
}
