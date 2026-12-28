package net.soulsweaponry.items.abilities.inventorytick;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.soulsweaponry.blocks.*;
import net.soulsweaponry.items.abilities.abilitykeybind.IKeybindAbility;
import net.soulsweaponry.registry.BlockRegistry;
import net.soulsweaponry.registry.ComponentRegistry;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public record CorruptGround(
        int range, float bonusRangePerLvl, float effectRange, float effectRangePerLvl, List<MobEffectInstance> effects
) implements IKeybindAbility {

    private static final Map<Block, WitheredBlock> TURNABLE_BLOCKS = Map.of(
            Blocks.GRASS_BLOCK, BlockRegistry.WITHERED_GRASS_BLOCK,
            Blocks.DIRT, BlockRegistry.WITHERED_DIRT
    );
    private static final Map<Block, WitheredGrass> TURNABLE_GRASS = Map.of(
            Blocks.SHORT_GRASS, BlockRegistry.WITHERED_GRASS,
            Blocks.FERN, BlockRegistry.WITHERED_FERN,
            Blocks.SWEET_BERRY_BUSH, BlockRegistry.WITHERED_BERRY_BUSH
    );
    private static final Map<Block, WitheredTallGrass> TURNABLE_TALL_PLANT = Map.of(
            Blocks.TALL_GRASS, BlockRegistry.WITHERED_TALL_GRASS,
            Blocks.LARGE_FERN, BlockRegistry.WITHERED_LARGE_FERN
    );

    @Override
    public void useKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        stack.set(ComponentRegistry.IS_CORRUPT_ACTIVE, !this.isActivated(stack));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        if (entity instanceof Player player && this.isActivated(stack) && !world.isClientSide()) {
            this.turnBlocks(player, world, player.blockPosition(), stack);
            if (player.tickCount % 40 == 0) {
                for (Entity target : world.getEntities(player,
                        player.getBoundingBox().inflate(this.effectRange + this.effectRangePerLvl * WeaponUtil.getUpgradeLevel(stack)))) {
                    if (!(target instanceof Player) && target instanceof LivingEntity living && !target.isAlliedTo(player)) {
                        this.effects.forEach(effect -> living.addEffect(new MobEffectInstance(effect)));
                    }
                }
            }
        }
    }

    public boolean isActivated(ItemStack stack) {
        return Optional.ofNullable(stack.get(ComponentRegistry.IS_CORRUPT_ACTIVE)).orElse(false);
    }

    public void turnBlocks(LivingEntity entity, Level world, BlockPos blockPos, ItemStack stack) {
        if (!entity.onGround()) {
            return;
        }
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        int range = (int) (this.range + this.bonusRangePerLvl * lvl);
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (BlockPos blockPos2 : BlockPos.betweenClosed(blockPos.offset(-range, -1, -range), blockPos.offset(range, -1, range))) {
            if (!world.getBlockState(blockPos2).isAir()) {
                for (Block turnBlock : TURNABLE_BLOCKS.keySet()) {
                    if (world.getBlockState(blockPos2).getBlock() == turnBlock) {
                        BlockState blockState = TURNABLE_BLOCKS.get(turnBlock).defaultBlockState();
                        if (!blockPos2.closerToCenterThan(entity.position(), range)) continue;
                        mutable.set(blockPos2.getX(), blockPos2.getY() + 1, blockPos2.getZ());
                        BlockState blockState2 = world.getBlockState(mutable);
                        if (blockState2.is(BlockTags.SMALL_FLOWERS)) world.setBlockAndUpdate(mutable, BlockRegistry.HYDRANGEA.defaultBlockState().setValue(WitheredFlower.CANNOT_TURN, false));
                        for (Block turnGrass : TURNABLE_GRASS.keySet()) if (blockState2.is(turnGrass)) world.setBlockAndUpdate(mutable, TURNABLE_GRASS.get(turnGrass).defaultBlockState());
                        for (Block turnTallPlant : TURNABLE_TALL_PLANT.keySet()) if (blockState2.is(turnTallPlant)) {
                            world.removeBlock(mutable, false);
                            DoublePlantBlock.placeAt(world, TURNABLE_TALL_PLANT.get(turnTallPlant).defaultBlockState(), mutable, 2);
                        }
                        if (blockState2.is(BlockTags.TALL_FLOWERS)) {
                            world.removeBlock(mutable, false);
                            DoublePlantBlock.placeAt(world, BlockRegistry.OLEANDER.defaultBlockState().setValue(WitheredTallFlower.CANNOT_TURN, false), mutable, 2);
                        }
                        world.setBlockAndUpdate(blockPos2, blockState);
                        world.scheduleTick(blockPos2, TURNABLE_BLOCKS.get(turnBlock), Mth.nextInt(entity.getRandom(), 50, 90));
                    } else if (world.getBlockState(blockPos2).getBlock() == TURNABLE_BLOCKS.get(turnBlock)) {
                        WitheredBlock block = (WitheredBlock) world.getBlockState(blockPos2).getBlock();
                        block.resetAge(world.getBlockState(blockPos2), world, blockPos2);
                    }
                }
            }
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.corrupt_ground").withStyle(ChatFormatting.WHITE),
                Component.translatable("tooltip.soulsweapons.corrupt_ground.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.corrupt_ground.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.corrupt_ground.3").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.corrupt_ground.4").withStyle(ChatFormatting.GRAY)
        );
    }
}
