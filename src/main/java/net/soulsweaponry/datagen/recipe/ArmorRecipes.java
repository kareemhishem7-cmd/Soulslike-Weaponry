package net.soulsweaponry.datagen.recipe;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.soulsweaponry.registry.ArmorRegistry;
import net.soulsweaponry.registry.ItemRegistry;

public class ArmorRecipes {

    public static void generateRecipes(RecipeOutput recipeExporter) {
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArmorRegistry.SOUL_INGOT_HELMET)
                .define('#', ItemRegistry.SOUL_INGOT)
                .pattern("###")
                .pattern("# #")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.SOUL_INGOT).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArmorRegistry.SOUL_INGOT_CHESTPLATE)
                .define('#', ItemRegistry.SOUL_INGOT)
                .pattern("# #")
                .pattern("###")
                .pattern("###")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.SOUL_INGOT).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArmorRegistry.SOUL_INGOT_LEGGINGS)
                .define('#', ItemRegistry.SOUL_INGOT)
                .pattern("###")
                .pattern("# #")
                .pattern("# #")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.SOUL_INGOT).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArmorRegistry.SOUL_INGOT_BOOTS)
                .define('#', ItemRegistry.SOUL_INGOT)
                .pattern("# #")
                .pattern("# #")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.SOUL_INGOT).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArmorRegistry.SOUL_ROBES_HELMET)
                .define('#', ItemRegistry.SOUL_INGOT)
                .define('L', Items.LEATHER)
                .pattern("#L#")
                .pattern("L L")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.SOUL_INGOT).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArmorRegistry.SOUL_ROBES_CHESTPLATE)
                .define('#', ItemRegistry.SOUL_INGOT)
                .define('L', Items.LEATHER)
                .pattern("# #")
                .pattern("L#L")
                .pattern("LLL")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.SOUL_INGOT).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArmorRegistry.SOUL_ROBES_LEGGINGS)
                .define('#', ItemRegistry.SOUL_INGOT)
                .define('L', Items.LEATHER)
                .pattern("#L#")
                .pattern("L L")
                .pattern("L L")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.SOUL_INGOT).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArmorRegistry.SOUL_ROBES_BOOTS)
                .define('#', ItemRegistry.SOUL_INGOT)
                .define('L', Items.LEATHER)
                .pattern("# #")
                .pattern("L L")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.SOUL_INGOT).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArmorRegistry.FORLORN_HELMET)
                .define('#', ItemRegistry.CRIMSON_INGOT)
                .define('L', ItemRegistry.SOUL_INGOT)
                .pattern("#L#")
                .pattern("L L")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.CRIMSON_INGOT).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArmorRegistry.FORLORN_CHESTPLATE)
                .define('#', ItemRegistry.CRIMSON_INGOT)
                .define('L', ItemRegistry.SOUL_INGOT)
                .pattern("# #")
                .pattern("L#L")
                .pattern("LLL")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.CRIMSON_INGOT).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArmorRegistry.FORLORN_LEGGINGS)
                .define('#', ItemRegistry.CRIMSON_INGOT)
                .define('L', ItemRegistry.SOUL_INGOT)
                .pattern("#L#")
                .pattern("L L")
                .pattern("L L")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.CRIMSON_INGOT).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArmorRegistry.FORLORN_BOOTS)
                .define('#', ItemRegistry.CRIMSON_INGOT)
                .define('L', ItemRegistry.SOUL_INGOT)
                .pattern("# #")
                .pattern("L L")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.CRIMSON_INGOT).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArmorRegistry.ARKENPLATE)
                .define('#', Items.IRON_INGOT)
                .define('n', Items.NETHERITE_INGOT)
                .define('N', ItemRegistry.ARKENSTONE)
                .define('D', ItemRegistry.SOUL_INGOT)
                .pattern("# #")
                .pattern("nNn")
                .pattern("D#D")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.ARKENSTONE).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArmorRegistry.WITHERED_CHEST)
                .define('#', Items.NETHER_BRICK)
                .define('n', Items.NETHERITE_INGOT)
                .define('N', ItemRegistry.WITHERED_DEMON_HEART)
                .define('D', ItemRegistry.CRIMSON_INGOT)
                .pattern("# #")
                .pattern("nNn")
                .pattern("D#D")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.WITHERED_DEMON_HEART).build()))
                .save(recipeExporter);
        WeaponRecipeProvider.smithingRecipeCombat(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), Ingredient.of(ArmorRegistry.ARKENPLATE), Ingredient.of(ItemRegistry.LORD_SOUL_NIGHT_PROWLER), ArmorRegistry.ENHANCED_ARKENPLATE, ItemRegistry.LORD_SOUL_NIGHT_PROWLER, recipeExporter);
        WeaponRecipeProvider.smithingRecipeCombat(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), Ingredient.of(Items.NETHERITE_HELMET), Ingredient.of(ArmorRegistry.CHAOS_CROWN), ArmorRegistry.CHAOS_HELMET, ArmorRegistry.CHAOS_CROWN, recipeExporter);
        WeaponRecipeProvider.smithingRecipeCombat(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), Ingredient.of(ArmorRegistry.WITHERED_CHEST), Ingredient.of(ItemRegistry.LORD_SOUL_DAY_STALKER), ArmorRegistry.ENHANCED_WITHERED_CHEST, ItemRegistry.LORD_SOUL_DAY_STALKER, recipeExporter);
    }
}