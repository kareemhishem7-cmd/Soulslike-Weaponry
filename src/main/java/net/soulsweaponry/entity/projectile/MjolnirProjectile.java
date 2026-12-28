package net.soulsweaponry.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entity.projectile.noclip.FrozenLightning;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.WeaponRegistry;
import net.soulsweaponry.util.WeaponUtil;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.util.GeckoLibUtil;

public class MjolnirProjectile extends ReturningProjectile implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);

    public MjolnirProjectile(EntityType<? extends MjolnirProjectile> entityType, Level world) {
        super(entityType, world);
    }

    public MjolnirProjectile(Level world, LivingEntity owner, ItemStack stack) {
        super(EntityRegistry.MJOLNIR_ENTITY_TYPE, owner, world, stack);
    }

    @Override
    public double getReturnSpeed(ItemStack stack) {
        return ConfigConstructor.mjolnir_return_speed + (double) WeaponUtil.getEnchantDamageBonus(this.getPickupItem())/2;
    }

    @Override
    public float getDamage(Entity target) {
        float f = ConfigConstructor.mjolnir_projectile_damage;
        if (target instanceof LivingEntity && this.level() instanceof ServerLevel serverWorld) {
            f = EnchantmentHelper.modifyDamage(serverWorld, this.getPickupItemStackOrigin(), target, this.damageSources().trident(this, this.getOwner()), f);
        }
        return f;
    }

    @Override
    public boolean collide(Entity owner, Entity target, DamageSource damageSource, float damage) {
        SoundEvent soundEvent = SoundEvents.TRIDENT_HIT;
        BlockPos blockPos;
        float g = 1f;
        boolean hitAxe = target instanceof LeviathanAxeEntity;
        boolean bl = target.hurt(damageSource, damage) || hitAxe;
        int strikes = 1;
        if (this.level().isThundering() || hitAxe) strikes = 3;
        if (bl && this.level() instanceof ServerLevel && this.level().canSeeSky(blockPos = target.blockPosition())) {
            for (int i = 0; i < strikes; i++) {
                LightningBolt lightningEntity = EntityType.LIGHTNING_BOLT.create(this.level());
                lightningEntity.moveTo(Vec3.atBottomCenterOf(blockPos));
                lightningEntity.setCause(owner instanceof ServerPlayer ? (ServerPlayer)owner : null);
                this.level().addFreshEntity(lightningEntity);
            }
            if (hitAxe) {
                FrozenLightning frozenLightning = EntityRegistry.FROZEN_LIGHTNING.create(this.level());
                frozenLightning.moveTo(Vec3.atBottomCenterOf(blockPos));
                this.level().addFreshEntity(frozenLightning);
            }
            soundEvent = SoundEvents.TRIDENT_THUNDER.value();
            g = 5.0f;
        }
        this.playSound(soundEvent, g, 1.0f);
        return bl;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        if (entity instanceof LeviathanAxeEntity) {
            return true;
        } else {
            return super.canHitEntity(entity);
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return WeaponRegistry.MJOLNIR.getDefaultInstance();
    }

    private PlayState predicate(AnimationState<?> state) {
        try {
            if (!this.inGround || this.isNoPhysics()) {
                state.getController().setAnimation(RawAnimation.begin().then("spin", Animation.LoopType.LOOP));
            } else {
                state.getController().setAnimation(RawAnimation.begin().then("idle", Animation.LoopType.LOOP));
            }
        } catch (Exception e) {
            return PlayState.STOP;
        }
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }
}