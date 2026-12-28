package net.soulsweaponry.entity.projectile;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entitydata.FrostData;
import net.soulsweaponry.items.abilities.posthit.Permafrost;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.WeaponRegistry;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.util.WeaponUtil;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.util.GeckoLibUtil;

public class LeviathanAxeEntity extends ReturningProjectile implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);

    public LeviathanAxeEntity(EntityType<? extends LeviathanAxeEntity> entityType, Level world) {
        super(entityType, world);
    }

    public LeviathanAxeEntity(Level world, LivingEntity owner, ItemStack stack) {
        super(EntityRegistry.LEVIATHAN_AXE_ENTITY_TYPE, owner, world, stack);
    }

    @Override
    public float getDamage(Entity target) {
        return ConfigConstructor.leviathan_axe_projectile_damage + WeaponUtil.getEnchantDamageBonus(this.getPickupItemStackOrigin());
    }

    @Override
    public boolean collide(Entity owner, Entity target, DamageSource damageSource, float damage) {
        if (!this.level().isClientSide && target instanceof MjolnirProjectile) {
            ParticleEvents.mjolnirLeviathanAxeCollision(this.level(), this.getX(), this.getY(), this.getZ());
            this.level().explode(null, this.getX(), this.getY(), this.getZ(), 6.0F, true, Level.ExplosionInteraction.TNT);
        }
        boolean damaged = target.hurt(damageSource, damage);
        if (damaged) {
            int enchant = WeaponUtil.getLevel(this.getPickupItemStackOrigin(), Enchantments.SHARPNESS);
            if (target instanceof LivingEntity living) {
                FrostData.addFrost(living, (int) ConfigConstructor.leviathan_axe_projectile_frost_buildup_on_collision);
                FrostData.setFrostSource(living, owner);
                living.addEffect(new MobEffectInstance(EffectRegistry.FREEZING, 200, enchant));
            }
            FrostData.setFrostSource(this, owner);
            Permafrost.iceExplosion(level(), this.blockPosition(), this, (enchant + 1) * 1.5f, enchant);
        }
        return damaged;
    }

    @Override
    public double getReturnSpeed(ItemStack stack) {
        return ConfigConstructor.leviathan_axe_return_speed + (double) WeaponUtil.getLevel(stack, Enchantments.SHARPNESS) /2f;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        if (entity instanceof MjolnirProjectile) {
            return true;
        } else {
            return super.canHitEntity(entity);
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return WeaponRegistry.LEVIATHAN_AXE.getDefaultInstance();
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