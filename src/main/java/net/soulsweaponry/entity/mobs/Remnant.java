package net.soulsweaponry.entity.mobs;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.registry.ArmorRegistry;
import net.soulsweaponry.registry.WeaponRegistry;

public class Remnant extends TamableAnimal {

    private int soulAmount = 3;

    public Remnant(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
        this.setTame(false, false);
        this.initEquip();
    }
    
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1D, true));
        this.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.0D, 10.0F, 5.0F));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true, entity -> !this.isTame()
                || !(this.getOwner() instanceof Player)));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Remnant.class, true, entity -> !this.isTame()
                && (entity instanceof Remnant remnant && remnant.isTame())));
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Mob.class, true, entity -> entity instanceof Enemy
                && !(entity instanceof Creeper) && this.isTame() && !this.isAlliedTo(entity)));
        if (!this.isTame()) {
            this.targetSelector.addGoal(6, new HurtByTargetGoal(this, ReturningKnight.class, Moonknight.class, Remnant.class, DayStalker.class, NightProwler.class).setAlertOthers());
        } else {
            this.targetSelector.addGoal(6, new HurtByTargetGoal(this).setAlertOthers());
        }
    }

    public static AttributeSupplier.Builder createRemnantAttributes() {
        return Mob.createMobAttributes()
        .add(Attributes.FOLLOW_RANGE, 30D)
        .add(Attributes.MAX_HEALTH, BossConfig.remnant_health)
        .add(Attributes.ARMOR, BossConfig.remnant_bonus_armor)
        .add(Attributes.MOVEMENT_SPEED, 0.3000000003D)
        .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    public void initEquip() {
        int[] chance = {6, 6, 2, 4, 1, 2, 2, 2};
        Item[] equipment = {
            ArmorRegistry.SOUL_INGOT_HELMET,
            ArmorRegistry.SOUL_INGOT_CHESTPLATE,
            ArmorRegistry.SOUL_INGOT_LEGGINGS,
            ArmorRegistry.SOUL_INGOT_BOOTS,
            Items.SHIELD,
            WeaponRegistry.TRANSLUCENT_SWORD,
            WeaponRegistry.TRANSLUCENT_GLAIVE,
            WeaponRegistry.TRANSLUCENT_DOUBLE_GREATSWORD,
        };
        EquipmentSlot[] spot = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET,
            EquipmentSlot.OFFHAND,
                //Needs a main-hand slot for each weapon
            EquipmentSlot.MAINHAND,
            EquipmentSlot.MAINHAND,
            EquipmentSlot.MAINHAND,
        };
        for (int i = 0; i < chance.length; i++) {
            int random = (new Random()).nextInt(10);
            if (random < chance[i]) {
                this.setItemSlot(spot[i], new ItemStack(equipment[i]));
            }
        }
    }

    public int getSoulAmount() {
        return this.soulAmount;
    }

    public void setSoulAmount(int amount) {
        this.soulAmount = amount;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        this.setOrderedToSit(false);
        return super.hurt(source, amount);
    }

    @Override
    public void aiStep() {
        this.setShiftKeyDown(this.isInSittingPose());
        super.aiStep();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.isOwnedBy(player) && player.getItemInHand(hand).isEmpty()) {
            this.setOrderedToSit(!this.isOrderedToSit());
            this.jumping = false;
            this.navigation.stop();
            this.setTarget(null);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        if (other instanceof OwnableEntity) {
            if (((OwnableEntity)other).getOwner() != null && this.getOwner() != null) {
                if (((OwnableEntity)other).getOwner() == this.getOwner()) {
                    return true;
                }
            }
        }
        return super.isAlliedTo(other);
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return true;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel world, AgeableMob entity) {
        return null;
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.HUSK_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.HUSK_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.HUSK_DEATH;
    }

    protected SoundEvent getStepSound() {
        return SoundEvents.HUSK_STEP;
    }

    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(this.getStepSound(), 0.15F, 1.0F);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("soul_amount")) {
            this.soulAmount = nbt.getInt("soul_amount");
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("soul_amount", this.soulAmount);
    }
}
