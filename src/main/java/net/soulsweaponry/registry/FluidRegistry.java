package net.soulsweaponry.registry;

import net.fabricmc.fabric.api.transfer.v1.fluid.CauldronFluidContent;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.block.*;
import net.minecraft.core.Registry;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.item.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FlowingFluid;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.fluid.PurifiedBloodCauldronBlock;
import net.soulsweaponry.fluid.PurifiedBlood;
import net.soulsweaponry.fluid.PurifiedBloodBlock;

public class FluidRegistry {

    public static FlowingFluid STILL_PURIFIED_BLOOD;
    public static FlowingFluid FLOWING_PURIFIED_BLOOD;
    public static Block PURIFIED_BLOOD_BLOCK;
    public static Item PURIFIED_BLOOD_BUCKET;

    public static PurifiedBloodCauldronBlock PURIFIED_BLOOD_CAULDRON;
    public static final CauldronInteraction.InteractionMap BLOOD_CAULDRON_BEHAVIOR = CauldronInteraction.newInteractionMap("purified_blood");

    public static void init() {
        STILL_PURIFIED_BLOOD = registerFluid("purified_blood", new PurifiedBlood.Still());
        FLOWING_PURIFIED_BLOOD = registerFluid("flowing_purified_blood", new PurifiedBlood.Flowing());
        PURIFIED_BLOOD_BLOCK = BlockRegistry.registerBlockAlone(new PurifiedBloodBlock(STILL_PURIFIED_BLOOD, BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)), "purified_blood_block");
        PURIFIED_BLOOD_BUCKET = ItemRegistry.registerItem(new BucketItem(STILL_PURIFIED_BLOOD, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)), "purified_blood_bucket");
    }

    public static FlowingFluid registerFluid(String id, FlowingFluid fluid) {
        return Registry.register(BuiltInRegistries.FLUID, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, id), fluid);
    }

    public static void registerCauldronBehavior() {
        CauldronInteraction.EMPTY.map().put(PURIFIED_BLOOD_BUCKET, (state, world, pos, player, hand, stack) -> CauldronInteraction.emptyBucket(
                world, pos, player, hand, stack, PURIFIED_BLOOD_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3), SoundEvents.BUCKET_EMPTY
        ));
        BLOOD_CAULDRON_BEHAVIOR.map().put(
                Items.BUCKET,
                (state, world, pos, player, hand, stack) -> CauldronInteraction.fillBucket(
                        state,
                        world,
                        pos,
                        player,
                        hand,
                        stack,
                        new ItemStack(PURIFIED_BLOOD_BUCKET),
                        state1 -> state1.getValue(LayeredCauldronBlock.LEVEL) == 3,
                        SoundEvents.BUCKET_FILL
                )
        );
        BLOOD_CAULDRON_BEHAVIOR.map().put(ItemRegistry.GLASS_VIAL, (state, world, pos, player, hand, stack) -> {//CauldronBehavior.WATER_CAULDRON_BEHAVIOR
            if (!world.isClientSide) {
                Item item = stack.getItem();
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, ItemRegistry.BLOOD_VIAL.getDefaultInstance()));
                player.awardStat(Stats.USE_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(item));
                LayeredCauldronBlock.lowerFillLevel(state, world, pos);
                world.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                world.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
            }
            return ItemInteractionResult.sidedSuccess(world.isClientSide);
        });
        BLOOD_CAULDRON_BEHAVIOR.map().put(
                Items.GLASS_BOTTLE,
                (state, world, pos, player, hand, stack) -> CauldronInteraction.fillBucket(
                        state,
                        world,
                        pos,
                        player,
                        hand,
                        stack,
                        PotionContents.createItemStack(Items.POTION, Potions.HEALING),
                        state1 -> state1.getValue(LayeredCauldronBlock.LEVEL) == 3,
                        SoundEvents.BUCKET_FILL
                )
        );
        PURIFIED_BLOOD_CAULDRON = BlockRegistry.registerBlockAlone(
                new PurifiedBloodCauldronBlock(Biome.Precipitation.NONE, BLOOD_CAULDRON_BEHAVIOR/*CauldronBehavior.WATER_CAULDRON_BEHAVIOR*/, BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON)),
                "purified_blood_cauldron"
        );
        CauldronFluidContent.registerCauldron(PURIFIED_BLOOD_CAULDRON, STILL_PURIFIED_BLOOD, FluidConstants.BOTTLE, LayeredCauldronBlock.LEVEL);
    }
}
