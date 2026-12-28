package net.soulsweaponry.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/**
 * If this replaced tall flowers, it will turn into a random tall flower
 * block instead of its previous form, just like {@link net.soulsweaponry.blocks.WitheredFlower}
 */
public class WitheredTallFlower extends WitheredTallGrass {

    private final Holder<MobEffect> effect;
    public static final BooleanProperty CANNOT_TURN = BooleanProperty.create("can_turn");
    private static final Supplier<List<Block>> TALL_FLOWERS = () -> BuiltInRegistries.BLOCK.stream().filter((block -> block.defaultBlockState().is(BlockTags.TALL_FLOWERS))).toList(); //NOTE: unsure if this works on servers (it should tho, right?)

    public WitheredTallFlower(Properties settings, Block replacedBlock, Holder<MobEffect> effect) {
        super(settings, replacedBlock);
        this.effect = effect;
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CANNOT_TURN);
    }

    @Override
    public Block getBlockToReturnAs() {
        return this.getRandomTallFlower();
    }

    private Block getRandomTallFlower() {
        return TALL_FLOWERS.get().get(new Random().nextInt(TALL_FLOWERS.get().size()));
    }

    @Override
    public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
        if (world.isClientSide() || world.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        if (entity instanceof LivingEntity) {
            ((LivingEntity)entity).addEffect(new MobEffectInstance(this.effect, 40));
        }
    }

    @Override
    public boolean canTurn(BlockGetter world, BlockPos pos, int maxNeighbors) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        mutable.setWithOffset(pos, Direction.DOWN);
        return !(world.getBlockState(mutable).getBlock() instanceof WitheredBlock) && !world.getBlockState(pos).getValue(CANNOT_TURN);
    }
}