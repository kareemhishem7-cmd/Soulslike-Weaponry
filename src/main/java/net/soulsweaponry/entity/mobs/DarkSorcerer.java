package net.soulsweaponry.entity.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.registry.ArmorRegistry;

import java.util.EnumSet;

public class DarkSorcerer extends Monster {

    public  DarkSorcerer(EntityType<? extends Monster> entityType, Level world) {
        super(entityType, world);
        this.initEquip();
    }

    private static final EntityDataAccessor<Boolean> BEAMING = SynchedEntityData.defineId(DarkSorcerer.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<BlockPos> BEAM_CORDS = SynchedEntityData.defineId(DarkSorcerer.class, EntityDataSerializers.BLOCK_POS);

    public static AttributeSupplier.Builder createSorcererAttributes() {
        return Mob.createMobAttributes()
        .add(Attributes.FOLLOW_RANGE, 25D)
        .add(Attributes.MAX_HEALTH, BossConfig.dark_sorcerer_health)
        .add(Attributes.ARMOR, BossConfig.dark_sorcerer_bonus_armor)
        .add(Attributes.MOVEMENT_SPEED, 0.3000000003D)
        .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader view) {
        BlockPos blockUnderEntity = new BlockPos(this.getBlockX(), this.getBlockY() - 1, this.getBlockZ());
        BlockState state = this.level().getBlockState(this.blockPosition());
        return view.isUnobstructed(this) && !level().containsAnyLiquid(this.getBoundingBox())
                && state.getBlock().isPossibleToRespawnInThis(state)
                && this.level().getBlockState(blockUnderEntity).is(Blocks.DEEPSLATE_TILES);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BEAMING, false);
        builder.define(BEAM_CORDS, BlockPos.ZERO);
    }

    public void setBeaming(boolean bl) {
        this.entityData.set(BEAMING, bl);
    }

    public boolean getBeaming() {
        return this.entityData.get(BEAMING);
    }

    public void setBeamCords(double x, double y, double z) {
        this.entityData.set(BEAM_CORDS, BlockPos.containing(x, y, z));
    }

    public BlockPos getBeamCords() {
        return this.entityData.get(BEAM_CORDS);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new BeamTargetGoal(this));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, ReturningKnight.class, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static boolean canSpawn(EntityType<DarkSorcerer> darkSorcererEntityType, ServerLevelAccessor serverWorldAccess, MobSpawnType spawnReason, BlockPos blockPos, RandomSource random) {
        return serverWorldAccess.getDifficulty() != Difficulty.PEACEFUL;
    }

    static class BeamTargetGoal extends Goal {
        private final DarkSorcerer user;
        private int attackTicks;
        private Path path;

        public BeamTargetGoal(DarkSorcerer user) {
            this.user = user;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.user.getTarget();
            if (target != null) {
                this.path = this.user.getNavigation().createPath(target, 0);
            }
            return target != null && target.isAlive() && this.user.canAttack(target) && this.path != null;
        }

        @Override
        public void stop() {
            this.user.setBeaming(false);
            super.stop();
        }

        public void tick() {
            attackTicks--;
            LivingEntity target = this.user.getTarget();
            double distanceToEntity = this.user.distanceToSqr(target);

            if (target != null) {
                this.user.getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ());

                //Heal boss when close
                if (target instanceof ReturningKnight) {
                    if (distanceToEntity < 150f) {
                        this.user.setBeaming(true);
                        this.user.setBeamCords(target.getBlockX(), target.getEyeY(), target.getBlockZ());
                        if (target.getHealth() < target.getMaxHealth()) {
                            target.setHealth(target.getHealth() + .5F + (float) ((ReturningKnight)target).getAttackingPlayers().size()/2f);
                        }
                    } else {
                        this.user.setBeaming(false);
                    }
                } else {
                    //Damage target each second
                    if (distanceToEntity < 150f) {
                        this.user.setBeaming(true);
                        this.user.setBeamCords(target.getBlockX(), target.getEyeY(), target.getBlockZ());
                        if (attackTicks < 0) {
                            target.hurt(this.user.level().damageSources().mobAttack(user), 2f);
                            attackTicks = 10;
                        }
                    } else {
                        this.user.setBeaming(false);
                        attackTicks = 10;
                    }
                }
                if (distanceToEntity < 100f) {
                    this.user.getNavigation().stop();
                }
                if (this.path != null && distanceToEntity > 100f) {
                    this.user.getNavigation().moveTo(this.path, 1D);
                }
                super.tick();
                
            }
        }
    }

    public void aiStep() {        
        if (this.getBeaming()) {
            double e = this.getBeamCords().getX() - this.getX();
            double f = this.getBeamCords().getY() - this.getEyeY();
            double g = this.getBeamCords().getZ() - this.getZ();
            double h = Math.sqrt(e * e + f * f + g * g);
            e /= h;
            f /= h;
            g /= h;
            double length = this.random.nextDouble();
            for (int i = 0; i < 10; i++) {
                length += .5f + this.random.nextDouble();
                this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getX() + e * length, this.getEyeY() + f * length, this.getZ() + g * length, 0.0D, 0.0D, 0.0D);
                this.level().addParticle(ParticleTypes.GLOW, this.getX() + e * length, this.getEyeY() + f * length, this.getZ() + g * length, 0.0D, 0.0D, 0.0D);
            }

            double dd = this.random.nextGaussian() * 0.05D;
            double ee = this.random.nextGaussian() * 0.05D;
            double newX = this.random.nextDouble() - 0.5D + this.random.nextGaussian() * 0.15D + dd;
            double newZ = this.random.nextDouble() - 0.5D + this.random.nextGaussian() * 0.15D + ee;
            double newY = this.random.nextDouble() - 0.5D + this.random.nextDouble() * 0.5D;
            float body = this.yBodyRot * 0.017453292F + Mth.cos((float)this.tickCount * 0.6662F) * 0.25F;
            float cosBody = Mth.cos(body);
            float sinBody = Mth.sin(body);
            this.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 78, 252, 223), this.getX() + (double)cosBody * 0.5D, this.getY() + 1.8D, this.getZ() + (double)sinBody * 0.5D, newX, newY, newZ);
            this.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 75, 32, 128), this.getX() - (double)cosBody * 0.5D, this.getY() + 1.8D, this.getZ() - (double)sinBody * 0.5D, newX, newY, newZ);
        }
        super.aiStep();
    }

    public void initEquip() {
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ArmorRegistry.SOUL_ROBES_HELMET));
        this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ArmorRegistry.SOUL_ROBES_CHESTPLATE));
        this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ArmorRegistry.SOUL_ROBES_LEGGINGS));
        this.setItemSlot(EquipmentSlot.FEET, new ItemStack(ArmorRegistry.SOUL_ROBES_BOOTS));
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return true;
    }
}
