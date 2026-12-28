package net.soulsweaponry.entity.projectile;

import org.jetbrains.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.WeaponRegistry;

public class DragonslayerSwordspearEntity extends ModPersistentProjectile {
    
    private static final EntityDataAccessor<Boolean> ENCHANTED = SynchedEntityData.defineId(DragonslayerSwordspearEntity.class, EntityDataSerializers.BOOLEAN);
    private boolean dealtDamage;

    public DragonslayerSwordspearEntity(EntityType<? extends DragonslayerSwordspearEntity> entityType, Level world) {
        super(entityType, world);
    }

    public DragonslayerSwordspearEntity(Level world, LivingEntity owner, ItemStack stack) {
        super(EntityRegistry.SWORDSPEAR_ENTITY_TYPE, owner, world, stack, stack);
        this.entityData.set(ENCHANTED, stack.hasFoil());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ENCHANTED, false);
    }

    @Override
    public void tick() {
        if (this.inGroundTime > 4) {
            this.dealtDamage = true;
        }
        if (this.tickCount > 60) {
            this.remove(RemovalReason.DISCARDED);
        }
        super.tick();
    }

    public boolean isEnchanted() {
        return this.entityData.get(ENCHANTED);
    }

    @Nullable
    protected EntityHitResult findHitEntity(Vec3 currentPosition, Vec3 nextPosition) {
        return this.dealtDamage ? null : super.findHitEntity(currentPosition, nextPosition);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return WeaponRegistry.DRAGONSLAYER_SWORDSPEAR.getDefaultInstance();
    }

    protected void onHitEntity(EntityHitResult entityHitResult) {
        Entity entity = entityHitResult.getEntity();
        float f = ConfigConstructor.dragonslayer_swordspear_projectile_damage;
        if (this.getOwner() == null || entity == null) {
            return;
        }
        DamageSource damageSource = this.level().damageSources().lightningBolt();
        if (entity instanceof LivingEntity && this.level() instanceof ServerLevel serverWorld) {
            f = EnchantmentHelper.modifyDamage(serverWorld, this.getPickupItemStackOrigin(), entity, damageSource, f);
        }
        Entity entity2 = this.getOwner();
        this.dealtDamage = true;
        SoundEvent soundEvent = SoundEvents.TRIDENT_HIT;
        if (entity.hurt(damageSource, f)) {
            if (entity.getType() == EntityType.ENDERMAN) {
                return;
            }
            if (this.level() instanceof ServerLevel serverWorld) {
                EnchantmentHelper.doPostAttackEffectsWithItemSource(serverWorld, entity, damageSource, this.getWeaponItem());
            }
            if (entity instanceof LivingEntity livingEntity) {
                this.doKnockback(livingEntity, damageSource);
                this.doPostHurtEffects(livingEntity);
            }
        }
        this.setDeltaMovement(this.getDeltaMovement().multiply(-0.01D, -0.1D, -0.01D));
        float g = 1.0F;
        if (!level().isClientSide()) {
            BlockPos blockPos = entity.blockPosition();
            if (this.level().canSeeSky(blockPos)) {
                for (int i = 0; i < ConfigConstructor.dragonslayer_swordspear_lightning_call_lightning_amount; i++) {
                    LightningBolt lightningEntity = EntityType.LIGHTNING_BOLT.create(this.level());
                    lightningEntity.moveTo(Vec3.atBottomCenterOf(blockPos));
                    lightningEntity.setCause(entity2 instanceof ServerPlayer ? (ServerPlayer)entity2 : null);
                    this.level().addFreshEntity(lightningEntity);
                    soundEvent = SoundEvents.TRIDENT_THUNDER.value();
                    g = 5.0F;
                }
            }
        }
        this.playSound(soundEvent, g, 1.0F);
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    @Override
    protected float getWaterInertia() {
        return 0.99F;
    }
    
    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean shouldAllowArrowSticking() {
        return false;
    }
}
