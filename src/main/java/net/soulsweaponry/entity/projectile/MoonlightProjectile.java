package net.soulsweaponry.entity.projectile;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entitydata.FrostData;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.registry.WeaponRegistry;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Objects;

public class MoonlightProjectile extends ModPersistentProjectile implements GeoEntity {

    private static final EntityDataAccessor<Integer> MODEL_ROTATION = SynchedEntityData.defineId(MoonlightProjectile.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> EFFECT_TICKS = SynchedEntityData.defineId(MoonlightProjectile.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> EFFECT_AMPLIFIER = SynchedEntityData.defineId(MoonlightProjectile.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> APPLIED_EFFECT_ID = SynchedEntityData.defineId(MoonlightProjectile.class, EntityDataSerializers.STRING);
    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private float enchantBonusDamageMod = ConfigConstructor.moonlight_shortsword_projectile_bonus_enchant_damage_mod;//TODO make into variable that ShootMoonlight abilities call and change

    public MoonlightProjectile(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
        this.quickInit();
    }
    
    public MoonlightProjectile(EntityType<? extends AbstractArrow> type, Level world, LivingEntity owner, ItemStack weaponStack) {
        super(type, owner, world, weaponStack, weaponStack);
        this.quickInit();
    }

    public MoonlightProjectile(EntityType<? extends AbstractArrow> type, Level world, LivingEntity owner) {
        super(type, owner, world, WeaponRegistry.MOONLIGHT_GREATSWORD.getDefaultInstance(), WeaponRegistry.MOONLIGHT_GREATSWORD.getDefaultInstance());
        this.quickInit();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return WeaponRegistry.MOONLIGHT_GREATSWORD.getDefaultInstance();
    }

    private void quickInit() {
        this.setMaxAge(30);
        this.setAreaParticle(ParticleRegistry.NIGHTFALL_PARTICLE);
        this.setDespawnParticle(ParticleTypes.SOUL_FIRE_FLAME);
        this.setDespawnParticleCount(75);
        this.setTrailParticle(ParticleTypes.GLOW);
        this.setDespawnParticleCount(4);
        this.setDespawnParticleExpansion(0.125f);
        this.setAllowArrowSticking(false);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MODEL_ROTATION, 0);
        builder.define(EFFECT_TICKS, 0);
        builder.define(EFFECT_AMPLIFIER, 0);
        builder.define(APPLIED_EFFECT_ID, "");
    }

    public void setAgeAndPoints(int maxAge, int explosionPoints, byte tickParticleAmount) {
        this.setMaxAge(maxAge);
        this.setDespawnParticleCount(explosionPoints);
        this.setTrailParticleCount(tickParticleAmount);
    }

    public void setModelRotation(int degrees) {
        this.entityData.set(MODEL_ROTATION, degrees);
    }

    public int getModelRotation() {
        return this.entityData.get(MODEL_ROTATION);
    }

    public void tick() {
        super.tick();
        Vec3 vec3d = this.getDeltaMovement();
        double e = vec3d.x;
        double f = vec3d.y;
        double g = vec3d.z;
        for (int i = 0; i < this.getTrailParticleCount(); ++i) {
            this.level().addParticle(this.getTrailParticle(), this.getX() + e * (double)i / 4.0D, this.getY() + f * (double)i / 4.0D, this.getZ() + g * (double)i / 4.0D, -e, -f + 0.2D, -g);
        }
        for (int i = 0; i < this.getAreaParticleCount(); i++) {
            this.level().addParticle(ParticleRegistry.NIGHTFALL_PARTICLE, this.getRandomX(0.5f), this.getRandomY() - 0.5f, this.getRandomZ(0.5f), 0, 0, 0);
        }
        if (this.tickCount > this.getMaxAge()) {
            this.discard(); 
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        this.discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        if (entityHitResult.getEntity() instanceof LivingEntity living && this.level() instanceof ServerLevel serverWorld) {
            DamageSource damageSource = this.damageSources().arrow(this, this.getOwner());
            float bonus = EnchantmentHelper.modifyDamage(serverWorld, this.getPickupItemStackOrigin(), living, damageSource, 0);
            //TODO the bonus line is already calculated in super.onEnityHit, check with sout with and without line and with and without enchants
            this.setBaseDamage(this.getBaseDamage() + bonus * this.enchantBonusDamageMod);
        }
        super.onHitEntity(entityHitResult);
        if (this.getAppliedEffectTicks() > 0 && this.getAppliedEffectId().isEmpty() && entityHitResult.getEntity() != null) {
            entityHitResult.getEntity().setRemainingFireTicks(this.getAppliedEffectTicks());
        }
        if (!this.getAppliedEffectId().isEmpty() && entityHitResult.getEntity() instanceof LivingEntity target) {
            Holder<MobEffect> effect = this.getAppliedEffect();
            if (effect.equals(EffectRegistry.FREEZING) && this.getOwner() != null) {
                FrostData.setFrostSource(target, this.getOwner());
            }
            target.addEffect(new MobEffectInstance(effect, this.getAppliedEffectTicks(), this.getEffectAmplifier()));
        }
        this.discard();
    }

    public void detonateEntity(Level world, double x, double y, double z, double points, float sizeModifier) {
        for (Vec3 vec : ParticleHandler.getSphereParticleCords(points, sizeModifier)) {
            world.addParticle(this.getDespawnParticle(), true, x, y, z, vec.x, vec.y, vec.z);
        }
    }

    @Override
    public void onClientRemoval() {
        super.onClientRemoval();
        this.detonateEntity(level(), this.getX(), this.getY(), this.getZ(), this.getDespawnParticleCount(), this.getDespawnParticleExpansion());
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.GENERIC_EXPLODE.value();
    }

    protected float getWaterInertia() {
        return 1.01F;
    }

    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    /**
     * Duration of the custom applied effect in ticks. If no custom id is set to {@code #setAppliedEffectId} and
     * this has greater value than 0, then the effect will default to fire.
     * @param ticks duration in ticks
     */
    public void setAppliedEffectDuration(int ticks) {
        this.entityData.set(EFFECT_TICKS, ticks);
    }

    public int getAppliedEffectTicks() {
        return this.entityData.get(EFFECT_TICKS);
    }

    public String getAppliedEffectId() {
        return this.entityData.get(APPLIED_EFFECT_ID);
    }

    /**
     * Apply a status effect when hitting an entity. Setting this string to empty or not updating it while
     * {@code #getAppliedEffectTicks} is greater than 0 makes the applied effect default to fire.
     * @param string string id of the effect
     */
    public void setAppliedEffectId(String string) {
        this.entityData.set(APPLIED_EFFECT_ID, string);
    }

    /**
     * Apply a status effect when hitting an entity. Not updating it while
     * {@code #getAppliedEffectTicks} is greater than 0 makes the applied effect default to fire.
     * @param effect effect
     */
    public void setAppliedStatusEffect(MobEffect effect) {
        this.setAppliedEffectId(Objects.requireNonNull(BuiltInRegistries.MOB_EFFECT.getKey(effect)));
    }

    public void setAppliedEffectId(ResourceLocation identifier) {
        this.setAppliedEffectId(identifier.toString());
    }

    public Holder<MobEffect> getAppliedEffect() {
        var effect = BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(this.getAppliedEffectId()));
        if (effect.isPresent()) {
            return effect.get();
        }
        return EffectRegistry.FREEZING;
    }

    public int getEffectAmplifier() {
        return this.entityData.get(EFFECT_AMPLIFIER);
    }

    public void setEffectAmplifier(int amplifier) {
        this.entityData.set(EFFECT_AMPLIFIER, amplifier);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("ModelRotation", this.getModelRotation());
        nbt.putString("AppliedEffectId", this.getAppliedEffectId());
        nbt.putInt("AppliedEffectAmplifier", this.getEffectAmplifier());
        nbt.putInt("AppliedEffectTicks", this.getAppliedEffectTicks());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("ModelRotation")) {
            this.setModelRotation(nbt.getInt("ModelRotation"));
        }
        if (nbt.contains("AppliedEffectId")) {
            this.setAppliedEffectId(nbt.getString("AppliedEffectId"));
        }
        if (nbt.contains("AppliedEffectAmplifier")) {
            this.setEffectAmplifier(nbt.getInt("AppliedEffectAmplifier"));
        }
        if (nbt.contains("AppliedEffectTicks")) {
            this.setAppliedEffectDuration(nbt.getInt("AppliedEffectTicks"));
        }
    }

    @Override
    public boolean shouldAllowArrowSticking() {
        return false;
    }
}