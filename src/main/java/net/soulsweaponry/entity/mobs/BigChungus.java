package net.soulsweaponry.entity.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.*;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BigChungus extends TamableAnimal implements InventoryCarrier {

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(BigChungus.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> AGGRESSIVE = SynchedEntityData.defineId(BigChungus.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> TRADE_TICKS = SynchedEntityData.defineId(BigChungus.class, EntityDataSerializers.INT);
    private boolean healthUpdated = false;
    private final SimpleContainer inventory = new SimpleContainer(1);
    private int maxTradeCount = 16;
    private float turnChance = 1f / this.maxTradeCount;
    public static final ResourceKey<LootTable> CHUNGUS_TRADES = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "gameplay/chungus_bartering"));

    public BigChungus(EntityType<? extends BigChungus> entityType, Level world) {
        super(entityType, world);
        this.xpReward = 50;
        this.setTame(false, false);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 2.0D, false));
        this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.0D, 10.0F, 5.0F));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true, p -> (!p.hasEffect(EffectRegistry.CHUNGUS_TONIC_EFFECT) || this.isAggressive()) && !this.isTame()));
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Mob.class, true, entity -> entity instanceof Enemy
                && !(entity instanceof Creeper) && this.isTame() && !this.isAlliedTo(entity)));
        this.targetSelector.addGoal(6, new HurtByTargetGoal(this).setAlertOthers());
    }

    public static AttributeSupplier.Builder createChungusAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 35D)
                .add(Attributes.MAX_HEALTH, BossConfig.moderatly_sized_chungus_heath)
                .add(Attributes.ARMOR, BossConfig.moderatly_sized_chungus_armor)
                .add(Attributes.MOVEMENT_SPEED, 0.30000001192092896D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader view) {
        BlockPos blockUnderEntity = new BlockPos(this.getBlockX(), this.getBlockY() - 1, this.getBlockZ());
        BlockPos positionEntity = new BlockPos(this.getBlockX(), this.getBlockY(), this.getBlockZ());
        BlockState state = this.level().getBlockState(positionEntity);
        return view.isUnobstructed(this) && this.level().isNight() && !level().containsAnyLiquid(this.getBoundingBox())
                && state.getBlock().isPossibleToRespawnInThis(state)
                && this.level().getBlockState(blockUnderEntity).isValidSpawn(view, blockUnderEntity, EntityRegistry.BIG_CHUNGUS)
                && this.isSpawnable() && this.checkForMonolith();
    }

    public boolean checkForMonolith() {
        BlockPos entityPos = this.blockPosition();
        int radius = (int) ConfigConstructor.chungus_monolith_radius;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z <= radius * radius) {
                    BlockPos checkPos = entityPos.offset(x, 0, z);
                    Block block = this.level().getBlockState(checkPos).getBlock();
                    if (block == BlockRegistry.CHUNGUS_MONOLITH) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean isSpawnable() {
        return ConfigConstructor.can_moderatly_sized_chungus_spawn;
    }

    protected SoundEvent getAmbientSound() {
        return SoundRegistry.BIG_CHUNGUS_EVENT;
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RABBIT_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundRegistry.FART_EVENT;
    }

    protected SoundEvent getStepSound() {
        return SoundEvents.PIG_STEP;
    }

    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(this.getStepSound(), 0.15F, 1.0F);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!this.healthUpdated) {
            int rand = this.getRandom().nextInt(100);
            switch (rand) {
                case 1 -> {
                    this.setState(ChungusStates.BOSNIAN);
                    this.updateStats(50f, 200);
                }
                case 2,3,4,5 -> this.setState(ChungusStates.DREAM);
                default -> this.setState(ChungusStates.NORMAL);
            }
            this.healthUpdated = true;
        }
        if (!this.getInventory().isEmpty() && !this.isAggressive()) {
            this.increaseTradeTicks(1);
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 250, true, false));
            this.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 250, true, false));
            if (this.getTradeTicks() >= 60 && !this.level().isClientSide) {
                this.inventory.removeAllItems();
                switch (this.getState()) {
                    case BOSNIAN -> ParticleHandler.particleSphereList(this.level(), 10, this.getX(), this.getY(), this.getZ(), ParticleEvents.DARK_EXPLOSION_LIST, 0.2f);
                    case DREAM -> {
                        Item item = this.getRandom().nextBoolean() ? Items.ENDER_PEARL : Items.BLAZE_ROD;
                        for (int i = 0; i < this.getRandom().nextIntBetweenInclusive(1, 9); i++) {
                            this.trade(item.getDefaultInstance());
                        }
                    }
                    default -> this.trade(this.getBarterItem());
                }
                this.setTradeTicks(0);
            }
        }
    }

    private void trade(ItemStack stack) {
        ItemEntity entity = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), stack);
        entity.setDeltaMovement(0, 0.5f, 0);
        this.level().addFreshEntity(entity);
        this.maxTradeCount = Math.max(this.maxTradeCount - 1, 1);
        this.turnChance = 1f / this.maxTradeCount;
        if (this.getRandom().nextFloat() < this.turnChance) {
            this.setState(ChungusStates.BOSNIAN);
            this.updateStats(50f, 200);
            ParticleHandler.particleSphereList(this.level(), 10, this.getX(), this.getY(), this.getZ(), ParticleEvents.DARK_EXPLOSION_LIST, 0.2f);
        }
    }

    private void updateStats(float health, int exp) {
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        this.setHealth(health);
        this.xpReward = exp;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.getTradeTicks() > 0) {
            if (this.getTradeTicks() % 4 == 0) {
                for (int i = 0; i < 3; i++) {
                    this.level().addParticle(ParticleTypes.COMPOSTER, this.getRandomX(0.8f), this.getRandomY() + .2f, this.getRandomZ(0.8f), 0, 0, 0);
                }
            }
        }
    }

    public int getTradeTicks() {
        return this.entityData.get(TRADE_TICKS);
    }

    public void increaseTradeTicks(int i) {
        this.setTradeTicks(this.getTradeTicks() + i);
    }

    public void setTradeTicks(int i) {
        this.entityData.set(TRADE_TICKS, i);
    }

    public ChungusStates getState() {
        return ChungusStates.values()[this.entityData.get(STATE)];
    }

    public void setState(ChungusStates state) {
        for (int i = 0; i < ChungusStates.values().length; i++) {
            if (ChungusStates.values()[i].equals(state)) {
                this.entityData.set(STATE, i);
            }
        }
    }

    public void setStateId(int state) {
        this.entityData.set(STATE, state);
    }

    public int getStateId() {
        return this.entityData.get(STATE);
    }

    public boolean isAggressive() {
        return this.entityData.get(AGGRESSIVE);
    }

    public void setAggressive(boolean bl) {
        this.entityData.set(AGGRESSIVE, bl);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel world, AgeableMob entity) {
        return null;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, 0);
        builder.define(TRADE_TICKS, 0);
        builder.define(AGGRESSIVE, false);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("healthUpdated")) {
            this.healthUpdated = nbt.getBoolean("healthUpdated");
        }
        if (nbt.contains("state")) {
            this.setStateId(nbt.getInt("state"));
        }
        if (nbt.contains("tradeCounter")) {
            this.maxTradeCount = nbt.getInt("tradeCounter");
        }
        if (nbt.contains("turnChance")) {
            this.turnChance = nbt.getFloat("turnChance");
        }
        if (nbt.contains("aggressive")) {
            this.setAggressive(nbt.getBoolean("aggressive"));
        }
        this.readInventoryFromTag(nbt, this.registryAccess());
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putBoolean("healthUpdated", this.healthUpdated);
        nbt.putInt("state", this.getStateId());
        nbt.putInt("tradeCounter", this.maxTradeCount);
        nbt.putFloat("turnChance", this.turnChance);
        nbt.putBoolean("aggressive", this.isAggressive());
        this.writeInventoryToTag(nbt, this.registryAccess());
    }

    protected ItemStack addItem(ItemStack stack) {
        return this.inventory.addItem(stack);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel world, DamageSource source, boolean causedByPlayer) {
        super.dropCustomDeathLoot(world, source, causedByPlayer);
        this.inventory.removeAllItems().forEach(this::spawnAtLocation);
    }

    @Override
    public SimpleContainer getInventory() {
        return inventory;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (ConfigConstructor.can_chungus_barter && stack.is(ItemRegistry.CHUNGUS_EMERALD) && this.getInventory().isEmpty() && !this.isAggressive()) {
            this.addItem(stack);
            if (!player.isCreative()) {
                stack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
        if (this.isTame() && this.isOwnedBy(player) && this.getTradeTicks() == 0) {
            this.setOrderedToSit(!this.isOrderedToSit());
            if (this.isOrderedToSit()) {
                this.level().broadcastEntityEvent(this, EntityEvent.TAMING_FAILED);
            } else {
                this.level().broadcastEntityEvent(this, EntityEvent.POOF);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private ItemStack getBarterItem() {
        var server = this.level().getServer();
        if (server == null) {
            return Items.DIRT.getDefaultInstance();
        }
        LootTable lootTable = server.reloadableRegistries().getLootTable(CHUNGUS_TRADES);
        List<ItemStack> list = lootTable.getRandomItems(
                new LootParams.Builder((ServerLevel)this.level()).withParameter(LootContextParams.THIS_ENTITY, this).create(LootContextParamSets.PIGLIN_BARTER)
        );
        return list.isEmpty() ? Items.DIRT.getDefaultInstance() : list.getFirst();
    }

    @Override
    public boolean canPickUpLoot() {
        return this.inventory.isEmpty() && ConfigConstructor.can_chungus_barter;
    }

    @Override
    protected void pickUpItem(ItemEntity item) {
        if (item.getItem().is(ItemRegistry.CHUNGUS_EMERALD)) {
            this.getInventory().addItem(item.getItem());
            this.level().playSound(null, this.blockPosition(), SoundEvents.ITEM_PICKUP, this.getSoundSource(), 1f, 1f);
            item.getItem().shrink(1);
        }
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

    public static boolean canSpawnInDark(EntityType<? extends Mob> type, ServerLevelAccessor world, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
        return world.getDifficulty() != Difficulty.PEACEFUL && isSpawnDark(world, pos, random) && checkMobSpawnRules(type, world, spawnReason, pos, random);
    }

    public static boolean isSpawnDark(ServerLevelAccessor world, BlockPos pos, RandomSource random) {
        if (world.getBrightness(LightLayer.SKY, pos) > random.nextInt(32)) {
            return false;
        } else {
            DimensionType dimensionType = world.dimensionType();
            int i = dimensionType.monsterSpawnBlockLightLimit();
            if (i < 15 && world.getBrightness(LightLayer.BLOCK, pos) > i) {
                return false;
            } else {
                int j = world.getLevel().isThundering() ? world.getMaxLocalRawBrightness(pos, 10) : world.getMaxLocalRawBrightness(pos);
                return j <= dimensionType.monsterSpawnLightTest().sample(random);
            }
        }
    }

    public enum ChungusStates {
        NORMAL, BOSNIAN, DREAM
    }
}