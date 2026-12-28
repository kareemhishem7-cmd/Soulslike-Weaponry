package net.soulsweaponry.datagen.recipe;

import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Items;
import net.soulsweaponry.registry.BlockRegistry;
import net.soulsweaponry.registry.ItemRegistry;
import net.soulsweaponry.util.ModTags;

public class BlockRecipes {

    public static void generateRecipes(RecipeOutput recipeExporter) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockRegistry.ALTAR_BLOCK)
                .define('#', ItemRegistry.IRON_SKULL)
                .define('D', ItemRegistry.MOONSTONE)
                .define('O', Items.OBSIDIAN)
                .pattern(" # ")
                .pattern("DOD")
                .pattern("OOO")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.MOONSTONE).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockRegistry.BLACKSTONE_PEDESTAL)
                .define('X', Items.ENDER_PEARL)
                .define('O', Items.POLISHED_BLACKSTONE_BRICKS)
                .define('I', ItemRegistry.MOONSTONE)
                .define('Y', Items.OBSIDIAN)
                .pattern("I I")
                .pattern("XYX")
                .pattern("OOO")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.MOONSTONE).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockRegistry.CHUNGUS_MONOLITH)
                .define('O', Items.GOLDEN_CARROT)
                .define('D', Items.DEEPSLATE)
                .define('S', Items.STONE)
                .pattern(" S ")
                .pattern("SOS")
                .pattern("SDS")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(Items.GOLDEN_CARROT).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, BlockRegistry.CRACKED_INFUSED_BLACKSTONE)
                .define('#', ModTags.Items.LOST_SOUL)
                .define('C', Items.CRACKED_POLISHED_BLACKSTONE_BRICKS)
                .pattern(" # ")
                .pattern("#C#")
                .pattern(" # ")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LOST_SOUL).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, BlockRegistry.INFUSED_BLACKSTONE)
                .define('#', ModTags.Items.LOST_SOUL)
                .define('C', Items.POLISHED_BLACKSTONE_BRICKS)
                .pattern(" # ")
                .pattern("#C#")
                .pattern(" # ")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LOST_SOUL).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, BlockRegistry.MOONSTONE_BLOCK)
                .define('#', ItemRegistry.MOONSTONE)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.MOONSTONE).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, BlockRegistry.VERGLAS_BLOCK)
                .define('#', ItemRegistry.VERGLAS)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.VERGLAS).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, BlockRegistry.SOULFIRE_STAIN)
                .define('#', ModTags.Items.LOST_SOUL)
                .pattern("##")
                .pattern("##")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LOST_SOUL).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BlockRegistry.SOUL_LAMP)
                .define('#', ModTags.Items.LOST_SOUL)
                .define('C', Items.REDSTONE_LAMP)
                .pattern(" # ")
                .pattern("#C#")
                .pattern(" # ")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LOST_SOUL).build()))
                .save(recipeExporter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, BlockRegistry.CRIMSON_OBSIDIAN)
                .requires(ItemRegistry.CRIMSON_INGOT)
                .requires(Items.OBSIDIAN)
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.DEMON_HEART).build()))
                .save(recipeExporter);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, BlockRegistry.CHUNGUS_EMERALD_BLOCK)
                .define('#', ItemRegistry.CHUNGUS_EMERALD)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.CHUNGUS_EMERALD).build()))
                .save(recipeExporter);
    }
}