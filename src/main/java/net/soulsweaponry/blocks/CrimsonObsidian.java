package net.soulsweaponry.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.soulsweaponry.blocks.entity.CrimsonObsidianBlockEntity;
import net.soulsweaponry.fluid.PurifiedBloodCauldronBlock;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.FluidRegistry;
import net.soulsweaponry.util.ModTags;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

public class CrimsonObsidian extends BaseEntityBlock {

    public static final VoxelShape DRIP_COLLISION_SHAPE = Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0);
    public static final MapCodec<CrimsonObsidian> CODEC = simpleCodec(CrimsonObsidian::new);

    public CrimsonObsidian(Properties settings) {
        super(settings.randomTicks());
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        world.scheduleTick(pos, this, 20 + random.nextInt(40));
    }

    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        if (random.nextInt(5) == 0) {
            this.addParticles(world, random, pos, state, 1);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrimsonObsidianBlockEntity(pos, state);
    }

    @Override
    public void stepOn(Level world, BlockPos pos, BlockState state, Entity entity) {
        if (!world.isClientSide) {
            CrimsonObsidianBlockEntity blockEntity = (CrimsonObsidianBlockEntity) world.getBlockEntity(pos);
            if (blockEntity != null && !entity.getType().is(ModTags.Entities.SKELETONS) && entity.hurt(world.damageSources().hotFloor(), 1.0F)) {
                blockEntity.increaseBloodCount();
            }
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (!world.isClientSide) {
            BlockPos blockPos = getCauldronPos(world, pos, FluidRegistry.PURIFIED_BLOOD_CAULDRON);
            if (blockPos != null) {
                CrimsonObsidianBlockEntity blockEntity = (CrimsonObsidianBlockEntity) world.getBlockEntity(pos);
                BlockState blockState = world.getBlockState(blockPos);
                if (blockEntity != null && blockEntity.getBloodCount() >= 5) {
                    if (blockState.is(Blocks.CAULDRON)) {
                        world.setBlockAndUpdate(blockPos, FluidRegistry.PURIFIED_BLOOD_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 1));
                        this.addParticles(world, random, pos, state, 8);
                    } else if (blockState.is(FluidRegistry.PURIFIED_BLOOD_CAULDRON)) {
                        PurifiedBloodCauldronBlock cauldron = (PurifiedBloodCauldronBlock) blockState.getBlock();
                        if (!cauldron.isFull(blockState) && blockEntity.dripBlood()) {
                            cauldron.incrementFluidLevel(world, blockPos, blockState);
                            this.addParticles(world, random, pos, state, 8);
                        }
                    }
                }
            }
            world.scheduleTick(pos, this, 20 + random.nextInt(40));
        }
    }

    private void addParticles(Level world, RandomSource random, BlockPos pos, BlockState state, int amount) {
        Direction direction = Direction.DOWN;
        BlockPos blockPos = pos.relative(direction);
        BlockState blockState = world.getBlockState(blockPos);
        if (!state.canOcclude() || !blockState.isFaceSturdy(world, blockPos, direction.getOpposite())) {
            for (int i = 0; i < amount; i++) {
                double d = direction.getStepX() == 0 ? random.nextDouble() : 0.5D + (double)direction.getStepX() * 0.6D;
                double e = direction.getStepY() == 0 ? random.nextDouble() : 0.5D + (double)direction.getStepY() * 0.6D;
                double f = direction.getStepZ() == 0 ? random.nextDouble() : 0.5D + (double)direction.getStepZ() * 0.6D;
                if (world.isClientSide) {
                    world.addParticle(ParticleTypes.FALLING_LAVA, (double)pos.getX() + d, (double)pos.getY() + e, (double)pos.getZ() + f, 0.0D, 0.0D, 0.0D);
                } else {
                    ParticleHandler.singleParticle(world, ParticleTypes.FALLING_LAVA, (double)pos.getX() + d, (double)pos.getY() + e, (double)pos.getZ() + f, 0.0D, 0.0D, 0.0D);
                }
            }
        }
    }

    @Nullable
    public static BlockPos getCauldronPos(Level world, BlockPos pos, AbstractCauldronBlock acceptableCauldron) {
        Predicate<BlockState> predicate = state -> state.getBlock() instanceof AbstractCauldronBlock cauldron
                && (cauldron.equals(acceptableCauldron) || cauldron.equals(Blocks.CAULDRON));
        BiPredicate<BlockPos, BlockState> biPredicate = (posx, state) -> canDripThrough(world, posx, state);
        return searchInDirection(world, pos, Direction.DOWN.getAxisDirection(), biPredicate, predicate, 11).orElse(null);
    }

    public static boolean canDripThrough(BlockGetter world, BlockPos pos, BlockState state) {
        if (state.isAir()) {
            return true;
        } else if (state.isSolidRender(world, pos)) {
            return false;
        } else if (!state.getFluidState().isEmpty()) {
            return false;
        } else {
            VoxelShape voxelShape = state.getCollisionShape(world, pos);
            return !Shapes.joinIsNotEmpty(DRIP_COLLISION_SHAPE, voxelShape, BooleanOp.AND);
        }
    }

    public static Optional<BlockPos> searchInDirection(
            LevelAccessor world,
            BlockPos pos,
            Direction.AxisDirection direction,
            BiPredicate<BlockPos, BlockState> continuePredicate,
            Predicate<BlockState> stopPredicate,
            int range
    ) {
        Direction direction2 = Direction.get(direction, Direction.Axis.Y);
        BlockPos.MutableBlockPos mutable = pos.mutable();

        for (int i = 1; i < range; i++) {
            mutable.move(direction2);
            BlockState blockState = world.getBlockState(mutable);
            if (stopPredicate.test(blockState)) {
                return Optional.of(mutable.immutable());
            }

            if (world.isOutsideBuildHeight(mutable.getY()) || !continuePredicate.test(mutable, blockState)) {
                return Optional.empty();
            }
        }

        return Optional.empty();
    }
}
