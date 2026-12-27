package net.soulsweaponry.datagen.recipe;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.util.ModTags;

import java.util.concurrent.CompletableFuture;

public class WeaponRecipeProvider extends FabricRecipeProvider {

    public WeaponRecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    public void buildRecipes(RecipeOutput recipeExporter) {
        BlockRecipes.generateRecipes(recipeExporter);
        ItemRecipes.generateRecipes(recipeExporter);
        GunRecipes.generateRecipes(recipeExporter);
        WeaponRecipes.generateRecipes(recipeExporter);
        ArmorRecipes.generateRecipes(recipeExporter);
        UpgradeRecipes.generateRecipes(recipeExporter);
    }

    public static void smithingRecipe(Ingredient smithingTemplate, Ingredient base, Ingredient addition, Item output, RecipeCategory recipeCategory, Item itemCriterion, RecipeOutput recipeExporter) {
        SmithingTransformRecipeBuilder.smithing(smithingTemplate, base, addition, recipeCategory, output)
                .unlocks("has_item", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(itemCriterion).build()))
                .save(recipeExporter, ResourceLocation.parse(output.toString()));
    }

    public static void smithingRecipeCombat(Ingredient smithingTemplate, Ingredient base, Ingredient addition, Item output, Item itemCriterion, RecipeOutput recipeExporter) {
        SmithingTransformRecipeBuilder.smithing(smithingTemplate, base, addition, RecipeCategory.COMBAT, output)
                .unlocks("has_item", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(itemCriterion).build()))
                .save(recipeExporter, ResourceLocation.parse(output.toString()));
    }

    public static void smithingRecipeLordSoul(Ingredient base, Item output, RecipeCategory category, RecipeOutput recipeExporter) {
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), base, Ingredient.of(ModTags.Items.LORD_SOUL), category, output)
                .unlocks("has_lord_soul", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LORD_SOUL).build()))
                .save(recipeExporter, ResourceLocation.parse(output.toString()));
    }

    public static void smithingRecipeLordSoulCombat(Ingredient base, Item output, RecipeOutput recipeExporter) {
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), base, Ingredient.of(ModTags.Items.LORD_SOUL), RecipeCategory.COMBAT, output)
                .unlocks("has_lord_soul", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LORD_SOUL).build()))
                .save(recipeExporter, ResourceLocation.parse(output.toString()));
    }

    public static void smeltingRecipe(Ingredient ingredient, Item result, float expGain, int cookingTime, Item itemCriterion, RecipeOutput recipeExporter) {
        SimpleCookingRecipeBuilder.smelting(ingredient, RecipeCategory.MISC, result, expGain, cookingTime)
                .unlockedBy("has_item", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(itemCriterion).build()))
                .save(recipeExporter, ResourceLocation.parse(result.toString()));
    }

    public static void smeltingRecipe(Ingredient ingredient, Item result, float expGain, int cookingTime, TagKey<Item> itemTag, RecipeOutput recipeExporter) {
        SimpleCookingRecipeBuilder.smelting(ingredient, RecipeCategory.MISC, result, expGain, cookingTime)
                .unlockedBy("has_item", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(itemTag).build()))
                .save(recipeExporter, ResourceLocation.parse(result.toString()));
    }

    public static void smeltingRecipe(Ingredient ingredient, Item result, float expGain, int cookingTime, Item itemCriterion, RecipeOutput recipeExporter, String fileId) {
        SimpleCookingRecipeBuilder.smelting(ingredient, RecipeCategory.MISC, result, expGain, cookingTime)
                .unlockedBy("has_item", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(itemCriterion).build()))
                .save(recipeExporter, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, fileId));
    }

    public static void smeltingRecipe(Ingredient ingredient, Item result, float expGain, int cookingTime, TagKey<Item> itemTag, RecipeOutput recipeExporter, String fileId) {
        SimpleCookingRecipeBuilder.smelting(ingredient, RecipeCategory.MISC, result, expGain, cookingTime)
                .unlockedBy("has_item", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(itemTag).build()))
                .save(recipeExporter, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, fileId));
    }
}