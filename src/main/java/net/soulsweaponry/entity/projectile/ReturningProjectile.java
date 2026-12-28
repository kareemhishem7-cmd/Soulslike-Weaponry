package net.soulsweaponry.entity.projectile;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.entitydata.ReturningProjectileData;
import net.soulsweaponry.mixin.PersistentProjectileEntityAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public abstract class ReturningProjectile extends ModPersistentProjectile {

    public boolean dealtDamage;
    private boolean shouldReturn;
    private int returnTimer;
    public static final String DEALT_DAMAGE = "DealtDamage";
    public static final String SHOULD_RETURN = "ShouldReturn";

    public ReturningProjectile(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
        this.noCulling = true;
        this.setAllowArrowSticking(false);
    }

    public ReturningProjectile(EntityType<? extends AbstractArrow> type, LivingEntity owner, Level world, ItemStack weaponStack) {
        super(type, owner, world, weaponStack, weaponStack);
        this.noCulling = true;
        this.setAllowArrowSticking(false);
    }

    public abstract float getDamage(Entity target);
    public abstract boolean collide(Entity owner, Entity target, DamageSource damageSource, float damage);
    public abstract double getReturnSpeed(ItemStack stack);

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        Entity owner = this.getOwner() == null ? this : this.getOwner();
        Entity entity = entityHitResult.getEntity();
        DamageSource damageSource = this.damageSources().trident(this, owner);
        this.dealtDamage = true;
        if (this.collide(owner, entity, damageSource, this.getDamage(entity))) {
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
        this.setDeltaMovement(this.getDeltaMovement().multiply(-0.01, -0.1, -0.01));
    }

    public void saveOnPlayer(Player player) {
        UUID uuid = this.getUUID();
        UUID prevUuid = ReturningProjectileData.getReturningProjectileUuid(player);
        if (player.level() instanceof ServerLevel serverWorld) {
            if (prevUuid == null) {
                ReturningProjectileData.setReturningProjectileUuid(player, uuid);
                prevUuid = uuid;
            }
            Entity entity = serverWorld.getEntity(prevUuid);
            if (entity instanceof ReturningProjectile returning) {
                returning.setShouldReturn(true);
            }
            ReturningProjectileData.setReturningProjectileUuid(player, uuid);
        }
    }

    @Override
    public void tick() {
        if (this.inGroundTime > 4 || tickCount > 60) {
            this.dealtDamage = true;
        }
        if (!this.inGround && tickCount > 60) {
            this.setShouldReturn(true);
        }
        Entity owner = this.getOwner();
        double returnSpeed = this.getReturnSpeed(this.getPickupItem());
        if (this.shouldReturn() && (this.dealtDamage || this.isNoPhysics()) && owner != null) {
            this.setNoPhysics(true);
            Vec3 vec3d = owner.getEyePosition().subtract(this.position());
            //Note: When dying while it returns, it can get stuck inside the ground. Calling it back again fixes this though.
            if (!this.isOwnerAlive()) {
                this.setNoPhysics(false);
                this.setShouldReturn(false);
            } else {
                this.setPosRaw(this.getX(), this.getY() + vec3d.y * 0.015 * returnSpeed, this.getZ());
                if (this.level().isClientSide()) {
                    this.yOld = this.getY();
                }
                double d = 0.05 * returnSpeed;
                this.setDeltaMovement(this.getDeltaMovement().scale(0.95).add(vec3d.normalize().scale(d)));
                this.returnTimer++;
                DamageSource damageSource = this.level().damageSources().trident(this, owner);
                for (Entity entity1 : this.level().getEntities(this, this.getBoundingBox().inflate(0.2D))) {
                    if (entity1 instanceof LivingEntity target && !target.isAlliedTo(owner) && !this.ownedBy(entity1)) {
                        this.collide(owner, target, damageSource, this.getDamage(target));
                    }
                }
            }
        }
        if (this.pickup != Pickup.DISALLOWED) {
            for (Entity entity : this.level().getEntities(this, this.getBoundingBox())) {
                if (entity instanceof Player player && this.dealtDamage) {
                    if (this.getOwner() == null) {
                        this.insertStack(player);
                    } else {
                        if (this.ownedBy(player)) {
                            this.insertStack(player);
                        }
                    }
                }
            }
        }
        super.tick();
    }

    @Override
    protected void tickDespawn() {
        PersistentProjectileEntityAccessor accessor = (PersistentProjectileEntityAccessor) this;
        accessor.setLife(accessor.getLife() + 1);
        if (accessor.getLife() >= 1200) {
            this.setShouldReturn(true);
        }
    }

    public void insertStack(Player player) {
        int slot = player.getInventory().selected;
        if (!player.getInventory().getSelected().isEmpty()) {
            slot = -1;
        }
        boolean inserted = player.getInventory().add(slot, this.getPickupItem());
        if (inserted) {
            player.playSound(SoundEvents.ITEM_PICKUP, 1f, (float) this.random.nextGaussian() + .25f);
        }
        if (!inserted) {
            this.spawnAtLocation(this.getPickupItem(), 0.1f);
        }
        this.discard();
    }

    private void dropStack() {
        if (!this.level().isClientSide() && this.pickup == AbstractArrow.Pickup.ALLOWED) {
            this.spawnAtLocation(this.getPickupItem(), 0.1f);
        }
        this.discard();
    }

    public boolean shouldReturn() {
        return this.shouldReturn;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    public void setShouldReturn(boolean bl) {
        this.dealtDamage = bl;
        this.shouldReturn = bl;
        this.setNoPhysics(bl);
    }

    private boolean isOwnerAlive() {
        Entity entity = this.getOwner();
        if (entity == null || !entity.isAlive()) {
            return false;
        }
        if (entity instanceof LivingEntity living && living.isDeadOrDying()) {
            return false;
        }
        return !(entity instanceof ServerPlayer) || !entity.isSpectator();
    }

    @Nullable
    protected EntityHitResult findHitEntity(Vec3 currentPosition, Vec3 nextPosition) {
        if (this.dealtDamage) {
            return null;
        }
        return super.findHitEntity(currentPosition, nextPosition);
    }

    public int getReturnTimer() {
        return this.returnTimer;
    }

    @Override
    protected boolean tryPickup(Player player) {
        int slot = player.getInventory().selected;
        if (!player.getInventory().getSelected().isEmpty()) {
            slot = -1;
        }
        return super.tryPickup(player) || (this.isNoPhysics() && this.ownedBy(player) && player.getInventory().add(slot, this.getPickupItem()));
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains(SHOULD_RETURN)) {
            this.shouldReturn = nbt.getBoolean(SHOULD_RETURN);
        }
        if (nbt.contains("ReturnTimer")) {
            this.returnTimer = nbt.getInt("ReturnTimer");
        }
        this.dealtDamage = nbt.getBoolean(DEALT_DAMAGE);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putBoolean(DEALT_DAMAGE, this.dealtDamage);
        nbt.putBoolean(SHOULD_RETURN, this.shouldReturn);
        nbt.putInt("ReturnTimer", this.returnTimer);
    }

    @Override
    protected float getWaterInertia() {
        return 0.99f;
    }

    public boolean inGround() {
        return this.inGround;
    }

    @Override
    public boolean shouldAllowArrowSticking() {
        return false;
    }
}