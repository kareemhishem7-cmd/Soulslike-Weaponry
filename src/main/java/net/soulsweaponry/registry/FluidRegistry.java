package net.soulsweaponry.registry;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.transfer.v1.fluid.CauldronFluidContent;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FlowingFluid;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.fluid.PurifiedBlood;
import net.soulsweaponry.fluid.PurifiedBloodBlock;
import net.soulsweaponry.fluid.PurifiedBloodCauldronBlock;

public class FluidRegistry {

    public static FlowingFluid STILL_PURIFIED_BLOOD;
    public static FlowingFluid FLOWING_PURIFIED_BLOOD;
    public static Block PURIFIED_BLOOD_BLOCK;
    public static Item PURIFIED_BLOOD_BUCKET;

    public static PurifiedBloodCauldronBlock PURIFIED_BLOOD_CAULDRON;
    public static final CauldronInteraction.Dispatcher BLOOD_CAULDRON_BEHAVIOR = new CauldronInteraction.Dispatcher();

    public static void init() {
        STILL_PURIFIED_BLOOD = registerFluid("purified_blood", new PurifiedBlood.Still());
        FLOWING_PURIFIED_BLOOD = registerFluid("flowing_purified_blood", new PurifiedBlood.Flowing());
        PURIFIED_BLOOD_BLOCK = BlockRegistry.registerBlockAlone(new PurifiedBloodBlock(STILL_PURIFIED_BLOOD, BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)), "purified_blood_block");
        PURIFIED_BLOOD_BUCKET = ItemRegistry.registerItem(new BucketItem(STILL_PURIFIED_BLOOD, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)), "purified_blood_bucket");
    }

    public static FlowingFluid registerFluid(String id, FlowingFluid fluid) {
        return Registry.register(BuiltInRegistries.FLUID, Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, id), fluid);
    }

    public static void registerCauldronBehavior() {
        PURIFIED_BLOOD_CAULDRON = BlockRegistry.registerBlockAlone(
                new PurifiedBloodCauldronBlock(Biome.Precipitation.NONE, BLOOD_CAULDRON_BEHAVIOR, BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON)),
                "purified_blood_cauldron"
        );
        CauldronFluidContent.registerCauldron(PURIFIED_BLOOD_CAULDRON, STILL_PURIFIED_BLOOD, FluidConstants.BOTTLE, LayeredCauldronBlock.LEVEL);

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            BlockPos pos = hitResult.getBlockPos();
            BlockState state = world.getBlockState(pos);
            ItemStack stack = player.getItemInHand(hand);
            if (state.is(Blocks.CAULDRON) && stack.is(PURIFIED_BLOOD_BUCKET)) {
                if (!world.isClientSide()) {
                    Item item = stack.getItem();
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                    player.awardStat(Stats.FILL_CAULDRON);
                    player.awardStat(Stats.ITEM_USED.get(item));
                    world.setBlockAndUpdate(pos, PURIFIED_BLOOD_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
                    world.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                    world.gameEvent(null, GameEvent.FLUID_PLACE, pos);
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
    }
}
