package net.soulsweaponry.entity.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entity.ai.goal.FreyrSwordGoal;
import net.soulsweaponry.entitydata.FreyrSwordSummonData;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.WeaponRegistry;
import org.jetbrains.annotations.Nullable;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.util.GeckoLibUtil;

import java.util.UUID;

public class FreyrSwordEntity extends TamableAnimal implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private ItemStack stack;
    public static final BlockPos NULLISH_POS = BlockPos.ZERO;
    private static final EntityDataAccessor<Boolean> ATTACKING = SynchedEntityData.defineId(FreyrSwordEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<BlockPos> STATIONARY = SynchedEntityData.defineId(FreyrSwordEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Boolean> IS_STATIONARY = SynchedEntityData.defineId(FreyrSwordEntity.class, EntityDataSerializers.BOOLEAN);

    public FreyrSwordEntity(EntityType<? extends FreyrSwordEntity> entityType, Level world) {
        super(entityType, world);
        this.stack = new ItemStack(WeaponRegistry.FREYR_SWORD);
    }

    public FreyrSwordEntity(Level world, Player owner, ItemStack stack) {
        super(EntityRegistry.FREYR_SWORD_ENTITY_TYPE, world);
        this.stack = stack.copy();
        this.setTame(true, false);
        this.tame(owner);
    }

    public PlayState attack(AnimationState<?> state) {
        if (this.getAnimationAttacking()) {
            state.getController().setAnimation(RawAnimation.begin().then("attack_east", Animation.LoopType.LOOP));
            return PlayState.CONTINUE;
        }
        state.getController().stop();
        return PlayState.STOP;
    }

    private PlayState idle(AnimationState<?> state) {
        if (!this.getAnimationAttacking()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("idle"));
            return PlayState.CONTINUE;
        } else {
            return PlayState.STOP;
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        AnimationController<FreyrSwordEntity> attackController = new AnimationController<>(this, "attackController", 0, this::attack);
        AnimationController<FreyrSwordEntity> idleController = new AnimationController<>(this, "idleController", 0, this::idle);
        controllers.add(attackController);
        controllers.add(idleController);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FreyrSwordGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Slime.class, true));
        super.registerGoals();
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        // Don't attack players if friendly fire is off
        if (!ConfigConstructor.sword_of_freyr_entity_friendly_fire && other instanceof Player) {
            return true;
        }
        if (other instanceof OwnableEntity tameableOther) {
            if (tameableOther.getOwner() != null && this.getOwner() != null) {
                if (tameableOther.getOwner().equals(this.getOwner())) {
                    return true;
                }
            }
        }
        return super.isAlliedTo(other);
    }

    @Override
    public void tick() {
        this.noPhysics = true;
        super.tick();
        this.noPhysics = false;
    }

    @Override
    public void customServerAiStep() {
        super.customServerAiStep();
        if (this.getOwner() != null) {
            if (!this.isBlockPosNullish(this.getStationaryPos()) /* != null */) {
                if (this.getTarget() == null || this.distanceToSqr(this.stationaryAsVec3d()) > this.getFollowRange()) {
                    this.absMoveTo(this.getStationaryPos().getX(), this.getStationaryPos().getY(), this.getStationaryPos().getZ());
                    this.setAnimationAttacking(false);
                }
            } else {
                if (this.getTarget() == null || this.distanceToSqr(this.getOwner()) > this.getFollowRange()) {
                    Vec3 vecOwner = this.getOwner().getLookAngle();
                    double xAdd = 0;                    
                    if (this.getOwner().getXRot() < -50 || this.getOwner().getXRot() > 50) {
                        xAdd = vecOwner.x() > 0 ? -1 : 1;
                    }
                    Vec3 vecEdited = vecOwner.scale(-1.5).add(this.getOwner().position()).add(xAdd, 0, 0);
                    this.absMoveTo(vecEdited.x(), this.getOwner().getY(), vecEdited.z(), this.getOwner().getYRot() / 2, this.getOwner().getXRot());
                    this.setAnimationAttacking(false);
                }
            }
        }
    }

    @Override
    public int getAirSupply() {
        return 300;
    }

    @Nullable
    @Override
    public LivingEntity getOwner() {
        try {
            UUID uUID = this.getOwnerUUID();
            LivingEntity owner = uUID == null ? null : this.level().getPlayerByUUID(uUID);
            if (owner instanceof Player player) {
                UUID swordUuid = FreyrSwordSummonData.getSummonUuid(player);
                if (swordUuid != null && swordUuid.equals(this.getUUID())) {
                    return owner;
                } else {
                    return null;
                }
            }
        } catch (IllegalArgumentException var2) {
            return null;
        }
        return null;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.getOwner() == null || (this.getOwner() != null && this.getOwner().equals(player))) {
            if (!this.insertStack(player)) {
                this.setPosRaw(player.getX(), player.getEyeY(), player.getZ());
                this.dropStack();
            }
            this.discard();
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }

    public boolean insertStack(Player player) {
        int slot = player.getInventory().selected;
        if (!player.getInventory().getSelected().isEmpty()) {
            slot = -1;
        }
        return player.getInventory().add(slot, this.getStack());
    }

    public void dropStack() {
        ItemEntity entity = this.spawnAtLocation(this.stack);
        if (entity != null) entity.setExtendedLifetime();
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!level().isClientSide && this.blockPosition() != null) {
            this.level().playSound(null, this.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1f, 1f);
            this.stack.hurtAndBreak(10, this, EquipmentSlot.BODY);
            if (!((this.stack.getMaxDamage() - this.stack.getDamageValue()) <= 0)) {
                if (this.getOwner() != null && this.getOwner() instanceof Player player) {
                    if (!this.insertStack(player)) {
                        this.setPosRaw(player.getX(), player.getEyeY(), player.getZ());
                        this.dropStack();
                    }
                } else {
                    this.dropStack();
                }
            }
        }
        super.die(damageSource);
    }

    @Override
    public boolean canUsePortal(boolean allowVehicles) {
        return false;
    }

    /**
     * Since servers crash when the input is null, this function checks if the blockPos is
     * "null-ish", since it is highly unlikely the player will be on the coords xyz 0,
     * it will consider that position to be equal to null, from there on out
     * deciding whether it should stay behind the owner or not.
     */
    public boolean isBlockPosNullish(BlockPos pos) {
        return pos.getX() == 0 && pos.getY() == 0 && pos.getZ() == 0;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.tickCount % 4 == 0) {
            double random = this.getRandom().nextDouble();
            this.level().addParticle(ParticleTypes.GLOW, false,
                this.getX() + random/4 - random/8, this.getEyeY() - random*6 + random*6/2, this.getZ() + random/4 - random/8, 
                random/16 - random/32, random - random/2, random/16 - random/32);
        }
    }

    @Override
    public boolean requiresCustomPersistence() {
        return true;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    /**
     * When the owner disconnects, the entity will lose its bond. It will then
     * despawn after 3 seconds.
     */
    public int getNoOwnerAge() {
        return 60; //1200
    }

    public static AttributeSupplier.Builder createEntityAttributes() {
        return PathfinderMob.createLivingAttributes()
                .add(Attributes.FOLLOW_RANGE, 100)
                .add(Attributes.MAX_HEALTH, ConfigConstructor.sword_of_freyr_entity_health)
                .add(Attributes.ARMOR, ConfigConstructor.sword_of_freyr_entity_armor)
                .add(Attributes.ATTACK_DAMAGE, ConfigConstructor.sword_of_freyr_damage);
    }

    public double getFollowRange() {
        return this.getAttributeValue(Attributes.FOLLOW_RANGE);
    }

    public ItemStack getStack() {
        return this.stack;
    }

    protected void setStack(ItemStack stack) {
        if (!stack.isEmpty()) {
            this.stack = stack;
        } else {
            this.stack = this.getDefaultItemStack();
        }
    }

    public ItemStack getDefaultItemStack() {
        return WeaponRegistry.FREYR_SWORD.getDefaultInstance();
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    public void setAnimationAttacking(boolean bl) {
        this.entityData.set(ATTACKING, bl);
    }

    private boolean getAnimationAttacking() {
        return this.entityData.get(ATTACKING);
    }

    public BlockPos getStationaryPos() {
        return this.entityData.get(STATIONARY);
    }

    public void setStationaryPos(BlockPos pos) {
        if (this.entityData.get(IS_STATIONARY)) {
            this.entityData.set(STATIONARY, NULLISH_POS);
            this.entityData.set(IS_STATIONARY, false);
        } else {
            this.entityData.set(STATIONARY, pos);
            this.entityData.set(IS_STATIONARY, true);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() != null && this.getOwner() != null && source.getEntity().equals(this.getOwner())) {
            return false;
        }
        return super.hurt(source, amount);
    }

    public Vec3 stationaryAsVec3d() {
        return new Vec3(this.getStationaryPos().getX(), this.getStationaryPos().getY(), this.getStationaryPos().getZ());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTACKING, false);
        builder.define(STATIONARY, NULLISH_POS);
        builder.define(IS_STATIONARY, false);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ZOMBIE_ATTACK_IRON_DOOR;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel var1, AgeableMob var2) {
        return null;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected boolean canRide(Entity entity) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.put("item", this.stack.save(this.registryAccess()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("item", Tag.TAG_COMPOUND)) {
            this.setStack(ItemStack.parse(this.registryAccess(), nbt.getCompound("item")).orElse(this.getDefaultItemStack()));
        } else {
            this.setStack(this.getDefaultItemStack());
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }
}
