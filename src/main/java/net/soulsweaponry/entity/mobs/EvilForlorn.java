package net.soulsweaponry.entity.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.config.ConfigConstructor;

import java.util.Collections;
import java.util.Set;

public class EvilForlorn extends Forlorn {

    public static boolean canSpawn = ConfigConstructor.can_evil_forlorn_spawn;
    private static final Set<Block> BLOCK_BLACKLIST = Set.of(
            Blocks.WARPED_WART_BLOCK, Blocks.WARPED_NYLIUM, Blocks.WARPED_STEM, Blocks.SHROOMLIGHT, Blocks.CRIMSON_STEM, Blocks.NETHER_WART_BLOCK, Blocks.BASALT
    );

    public EvilForlorn(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
        this.setTame(false, false);
        Forlorn.initEquip(this, Collections.emptyMap());
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createForlornAttributes() {
        return Mob.createMobAttributes()
        .add(Attributes.FOLLOW_RANGE, 250D)
        .add(Attributes.MAX_HEALTH, BossConfig.evil_forlorn_health)
        .add(Attributes.ARMOR, BossConfig.evil_forlorn_bonus_armor)
        .add(Attributes.MOVEMENT_SPEED, 0.3000000003D)
        .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }
    
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(4, (new HurtByTargetGoal(this)).setAlertOthers());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().getDifficulty() == Difficulty.PEACEFUL && !level().isClientSide) {
            this.discard();
        }
        if (this.isInLava() && this.tickCount % 10 == 0) {
            this.hurt(this.damageSources().magic(), 1f);
        }
    }

    @Override
    public boolean isCurrentlyGlowing() {
        return true;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public int getTeamColor() {
        return 0x9e0010;
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader view) {
        BlockState state = this.level().getBlockState(this.blockPosition());
        return view.isUnobstructed(this) && !level().containsAnyLiquid(this.getBoundingBox())
                && state.getBlock().isPossibleToRespawnInThis(state)
                && level().getDifficulty() != Difficulty.PEACEFUL
                && !BLOCK_BLACKLIST.contains(this.level().getBlockState(this.blockPosition().below()).getBlock())
                && this.getBlockY() < 100 && this.getBlockY() > 40;
    }

    public static boolean canSpawn(EntityType<EvilForlorn> evilForlornEntityType, ServerLevelAccessor world, MobSpawnType spawnReason, BlockPos blockPos, RandomSource random) {
        return EvilForlorn.canSpawn;
    }
}
