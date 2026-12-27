package net.soulsweaponry.entity.projectile;

import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.api.entitystats.EntityPosture;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entitydata.FrostData;
import net.soulsweaponry.entitydata.PostureData;
import net.soulsweaponry.items.abilities.ChainLightning;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.ItemRegistry;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.util.WeaponUtil;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public class SilverBulletEntity extends ModPersistentProjectile implements GeoEntity, IPostureLossProjectile {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private int postureLoss;
    private boolean isEthereal;
    private float explosionPower;
    private float chainLightningDamage;
    private float chainLightningRange;
    private int blightCarrier;
    private int freezeAmplifier;
    private int tether;
    private int maxEchoDelay;
    private int maxAge = 60;
    private static final EntityDataAccessor<Boolean> ECHO_COPY = SynchedEntityData.defineId(SilverBulletEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ECHO_TIMER = SynchedEntityData.defineId(SilverBulletEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RICOCHET_BOUNCES = SynchedEntityData.defineId(SilverBulletEntity.class, EntityDataSerializers.INT);

    public SilverBulletEntity(EntityType<? extends SilverBulletEntity> entityType, Level world) {
        super(entityType, world);
    }

    public SilverBulletEntity(Level world, LivingEntity owner, ItemStack bullet) {
        super(EntityRegistry.SILVER_BULLET_ENTITY_TYPE, owner, world, bullet, null);
    }

    public SilverBulletEntity(EntityType<? extends SilverBulletEntity> entityType, Level world, LivingEntity owner, ItemStack bullet) {
        super(entityType, owner, world, bullet, null);
    }

    @Override
    public void tick() {
        if (this.isEchoCopy()) {
            this.reduceEchoCopyTimer();
            if (this.getEchoCopyTimer() > 0) {
                float spread = this.getBbWidth() * 0.1f;
                if (this.level().isClientSide) {
                    this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY(0.5f), this.getZ(),
                            this.random.nextFloat() * spread - spread / 2f, this.random.nextFloat() * spread - spread / 2f, this.random.nextFloat() * spread - spread / 2f);
                }
                return;
            }
        }
        if (this.isNoPhysics()) {
            this.setXRot(0f);
            this.setYRot(0f);
            Vec3 currentPos = this.position();
            Vec3 velocity = this.getDeltaMovement();
            Vec3 nextPos = currentPos.add(velocity);
            EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                    this,
                    currentPos,
                    nextPos,
                    this.getBoundingBox().expandTowards(velocity).inflate(1.0D),
                    e -> e instanceof LivingEntity && e != this.getOwner(), 5D
            );
            if (entityHit != null) {
                this.onHitEntity(entityHit);
                return;
            }
        }
        super.tick();
        if (this.isNoPhysics()) {
            this.setXRot(0f);
            this.setYRot(0f);
        }
        if (!this.inGround) {
            Vec3 vec3d = this.getDeltaMovement();
            double e = vec3d.x;
            double f = vec3d.y;
            double g = vec3d.z;
            for (int i = 0; i < 2; ++i) {
                this.level().addParticle(this.isEchoCopy() ? ParticleRegistry.ECHO_SMOKE : ParticleTypes.SMOKE, this.getX() + e * (double)i / 4.0D, this.getY() + f * (double)i / 4.0D + 0.25f, this.getZ() + g * (double)i / 4.0D, -e*0.2, (-f + 0.2D)*0.2, -g*0.2);
            }
        }
        if (this.tickCount > this.getMaxAge() || this.inGroundTime >= 10) {
            this.discard();
        }
    }

    @Override
    public void onClientRemoval() {
        super.onClientRemoval();
        for (int i = 0; i < 4; i++) {
            float spread = this.getBbWidth() * 0.3f;
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY(0.5f), this.getZ(),
                    this.random.nextFloat() * spread - spread / 2f, this.random.nextFloat() * spread - spread / 2f, this.random.nextFloat() * spread - spread / 2f);
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        HitResult.Type type = hitResult.getType();
        if (this.isEchoCopy() && type == HitResult.Type.ENTITY) {
            EntityHitResult entityHitResult = (EntityHitResult) hitResult;
            if (entityHitResult.getEntity() == this.getOwner()) {
                return;
            }
        }
        super.onHit(hitResult);
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.STONE_BREAK;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        if (this.getRicochetBounces() > 0) {
            this.setRicochetBounces(this.getRicochetBounces() - 1);
            Predicate<LivingEntity> isPet = e ->
                    this.getOwner() instanceof LivingEntity owner
                            && e instanceof TamableAnimal tame
                            && tame.getOwner() != null
                            && tame.getOwner().equals(owner);

            LivingEntity newTarget = null;
            if (this.getOwner() instanceof LivingEntity owner) {
                LivingEntity target = owner.getLastHurtMob();
                if (target != null && target.isAlive() && !isPet.test(target)
                        && canSee(target) && target != owner) {
                    newTarget = target;
                }
            }
            if (newTarget == null) {
                double searchRadius = 8.0;
                AABB box = this.getBoundingBox().inflate(searchRadius);
                List<LivingEntity> candidates = this.level().getEntitiesOfClass(
                        LivingEntity.class,
                        box,
                        e -> e.isAlive() && e != this.getOwner() && !isPet.test(e)
                );
                newTarget = candidates.stream()
                        .filter(this::canSee)
                        .min(Comparator.comparingDouble(e -> e.distanceToSqr(this)))
                        .orElse(null);
            }

            Vec3 newDir;
            if (newTarget != null) {
                Vec3 from = this.position();
                Vec3 to = newTarget.position().add(0, newTarget.getBbHeight() * 0.5, 0);
                newDir = to.subtract(from).normalize();
            } else {
                Vec3i face = blockHitResult.getDirection().getNormal();
                Vec3 normal = new Vec3(face.getX(), face.getY(), face.getZ()).normalize();
                Vec3 incoming = this.getDeltaMovement().normalize();
                Vec3 reflect = incoming.subtract(normal.scale(2 * incoming.dot(normal))).normalize();
                // random jitter
                double jitterStrength = 0.2;
                Vec3 randVec = new Vec3(
                        this.random.nextGaussian(),
                        this.random.nextGaussian(),
                        this.random.nextGaussian()
                ).normalize();
                Vec3 perp = randVec.subtract(reflect.scale(randVec.dot(reflect))).normalize();
                newDir = reflect.add(perp.scale(jitterStrength)).normalize();
            }
            double oldSpeed = this.getDeltaMovement().length();
            double newSpeed = Math.max(oldSpeed - 1.5, 1.5);
            Vec3 vel = newDir.scale(newSpeed);
            this.setDeltaMovement(vel);
            this.hasImpulse = true;
            return;
        }
        super.onHitBlock(blockHitResult);
        this.discard();
    }

    /**
     * Returns true if there are no opaque blocks between the bullet and the entity's mid‐body.
     */
    private boolean canSee(LivingEntity e) {
        Vec3 start = this.position();
        Vec3 end = e.position().add(0, e.getBbHeight() * 0.5, 0);
        BlockHitResult ray = this.level().clip(new ClipContext(
                start, end,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                this
        ));
        // MISS means nothing blocked the path
        return ray.getType() == HitResult.Type.MISS;
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        if (entityHitResult.getEntity() instanceof LivingEntity target) {
            this.applyPostureLoss(target);
            int posture = PostureData.getPosture(target);
            if (!EntityPosture.isPostureDisabled(target) && posture >= EntityPosture.getMaxPostureLoss(target)) {
                this.onPostureBreak(target);
            }
            if (target.isInvertedHealAndHarm()) {
                this.setBaseDamage(this.getBaseDamage() + (ConfigConstructor.silver_bullet_undead_bonus_damage / this.getDeltaMovement().length()));
            }
            if (this.getOwner() instanceof LivingEntity owner) {
                if (this.chainLightningDamage > 0f) {
                    ChainLightning.trigger(this.level(), target, owner, this.getChainLightningDamage(), this.getChainLightningRange());
                }
            }
            if (this.getBlightCarrier() > 0) {
                MobEffectInstance instance = target.getEffect(EffectRegistry.BLIGHT);
                if (instance != null) {
                    target.addEffect(new MobEffectInstance(EffectRegistry.BLIGHT, (int) ConfigConstructor.blight_carrier_enchant_blight_duration, instance.getAmplifier() + this.getBlightCarrier() - 1));
                } else {
                    target.addEffect(new MobEffectInstance(EffectRegistry.BLIGHT, (int) ConfigConstructor.blight_carrier_enchant_blight_duration, this.getBlightCarrier() - 1));
                }
            }
        }
        super.onHitEntity(entityHitResult);
        if (this.getTether() > 0 && entityHitResult.getEntity() instanceof LivingEntity target) {
            Entity shooter = this.getOwner();
            if (shooter instanceof LivingEntity) {
                double resistanceFactor = Math.max(0.0, 1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                Vec3 toShooter = new Vec3(shooter.getX() - target.getX(), 0.0, shooter.getZ() - target.getZ());
                double distance = toShooter.length();
                double minRange = 1 + this.getTether() * ConfigConstructor.tether_enchant_min_activation_range_per_level;
                if (distance > minRange) {
                    double pullStrength = this.getTether() * ConfigConstructor.tether_enchant_drag_mod * resistanceFactor;
                    Vec3 pullVel = toShooter.normalize().scale(pullStrength);
                    double maxAllowedPull = distance - minRange;
                    if (pullVel.length() > maxAllowedPull) {
                        pullVel = pullVel.normalize().scale(maxAllowedPull);
                    }
                    target.push(pullVel.x, 0.1, pullVel.z);
                }
            }
        }
        if (this.explosionPower > 0f && this.level() instanceof ServerLevel serverWorld) {
            WeaponUtil.simulateExplosion(serverWorld, this.getOwner(), this.explosionPower, this.getX(), this.getY(), this.getZ());
        }
        this.discard();
    }

    private void onPostureBreak(LivingEntity target) {
        if (this.getFreezeAmplifier() > 0) {
            if (this.getOwner() != null) {
                FrostData.setFrostSource(target, this.getOwner());
            }
            target.addEffect(new MobEffectInstance(EffectRegistry.FREEZING, (int) ConfigConstructor.frostsilver_enchant_permafrost_duration, this.getFreezeAmplifier() - 1));
            target.level().playSound(null, target.blockPosition(), SoundEvents.SKELETON_CONVERTED_TO_STRAY, SoundSource.HOSTILE, 1f, 1f);
        }
    }

    public int getMaxAge() {
        return this.maxAge + this.getMaxEchoDelay();
    }

    public void setMaxAge(int maxAge) {
        this.maxAge = maxAge;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("postureLoss")) {
            this.setPostureLoss(nbt.getInt("postureLoss"));
        }
        if (nbt.contains("ethereal")) {
            this.isEthereal = nbt.getBoolean("ethereal");
        }
        if (nbt.contains("explosionPower")) {
            this.explosionPower = nbt.getFloat("explosionPower");
        }
        if (nbt.contains("chainLightningDamage")) {
            this.chainLightningDamage = nbt.getFloat("chainLightningDamage");
        }
        if (nbt.contains("chainLightningRange")) {
            this.chainLightningRange = nbt.getFloat("chainLightningRange");
        }
        if (nbt.contains("blightCarrier")) {
            this.blightCarrier = nbt.getInt("blightCarrier");
        }
        if (nbt.contains("freezeAmplifier")) {
            this.freezeAmplifier = nbt.getInt("freezeAmplifier");
        }
        if (nbt.contains("echoCopy")) {
            this.setEchoCopy(nbt.getBoolean("echoCopy"));
        }
        if (nbt.contains("echoCopyTimer")) {
            this.setEchoCopyTimer(nbt.getInt("echoCopyTimer"));
        }
        if (nbt.contains("tether")) {
            this.tether = nbt.getInt("tether");
        }
        if (nbt.contains("ricochetBounces")) {
            this.setRicochetBounces(nbt.getInt("ricochetBounces"));
        }
        if (nbt.contains("maxEchoDelay")) {
            this.setMaxEchoDelay(nbt.getInt("maxEchoDelay"));
        }
        if (nbt.contains("maxAge")) {
            this.maxAge = nbt.getInt("maxAge");
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("postureLoss", this.getPostureLoss());
        nbt.putBoolean("ethereal", this.isEthereal);
        nbt.putFloat("explosionPower", this.explosionPower);
        nbt.putFloat("chainLightningDamage", this.chainLightningDamage);
        nbt.putFloat("chainLightningRange", this.chainLightningRange);
        nbt.putInt("blightCarrier", this.blightCarrier);
        nbt.putInt("freezeAmplifier", this.freezeAmplifier);
        nbt.putBoolean("echoCopy", this.isEchoCopy());
        nbt.putInt("echoCopyTimer", this.getEchoCopyTimer());
        nbt.putInt("tether", this.tether);
        nbt.putInt("ricochetBounces", this.getRicochetBounces());
        nbt.putInt("maxEchoDelay", this.getMaxEchoDelay());
        nbt.putInt("maxAge", this.maxAge);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ECHO_COPY, false);
        builder.define(ECHO_TIMER, 0);
        builder.define(RICOCHET_BOUNCES, 0);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return ItemRegistry.SILVER_BULLET.getDefaultInstance();
    }

    public void setEthereal(boolean ethereal) {
        this.isEthereal = ethereal;
    }

    /**
     * Remember that noClip is the server & client side version of whether the entity is ethereal or not,
     * this variable is just a simple check.
     */
    public boolean isEthereal() {
        return this.isEthereal;
    }

    public void setPostureLoss(int postureLoss) {
        this.postureLoss = postureLoss;
    }

    public int getPostureLoss() {
        return postureLoss;
    }

    public void setExplosionPower(float explosionPower) {
        this.explosionPower = explosionPower;
    }

    public void setChainLightningDamage(float chainLightningDamage) {
        this.chainLightningDamage = chainLightningDamage;
    }

    public float getChainLightningDamage() {
        return this.chainLightningDamage;
    }

    public void setChainLightningRange(float chainLightningRange) {
        this.chainLightningRange = chainLightningRange;
    }

    public float getChainLightningRange() {
        return this.chainLightningRange;
    }

    public void setBlightCarrier(int blightCarrier) {
        this.blightCarrier = blightCarrier;
    }

    public int getBlightCarrier() {
        return this.blightCarrier;
    }

    public void setFreezeAmplifier(int freezeAmplifier) {
        this.freezeAmplifier = freezeAmplifier;
    }

    public int getFreezeAmplifier() {
        return this.freezeAmplifier;
    }

    public void setEchoCopy(boolean bl) {
        this.entityData.set(ECHO_COPY, bl);
    }

    public boolean isEchoCopy() {
        return this.entityData.get(ECHO_COPY);
    }

    public void setEchoCopyTimer(int amount) {
        this.entityData.set(ECHO_TIMER, amount);
    }

    private void reduceEchoCopyTimer() {
        this.setEchoCopyTimer(this.getEchoCopyTimer() - 1);
    }

    private int getEchoCopyTimer() {
        return this.entityData.get(ECHO_TIMER);
    }

    public void setTether(int tether) {
        this.tether = tether;
    }

    public int getTether() {
        return this.tether;
    }

    public void setRicochetBounces(int ricochetBounces) {
        this.entityData.set(RICOCHET_BOUNCES, ricochetBounces);
    }

    public int getRicochetBounces() {
        return this.entityData.get(RICOCHET_BOUNCES);
    }

    public int getMaxEchoDelay() {
        return this.maxEchoDelay;
    }

    public void setMaxEchoDelay(int maxEchoDelay) {
        this.maxEchoDelay = maxEchoDelay;
    }

    @Override
    public boolean shouldAllowArrowSticking() {
        return false;
    }
}
