package net.soulsweaponry.datagen.recipe;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.registry.GunRegistry;
import net.soulsweaponry.registry.ItemRegistry;
import net.soulsweaponry.util.ModTags;

public class GunRecipes {

    public static void generateRecipes(RecipeOutput recipeExporter) {
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, GunRegistry.HUNTER_CANNON)
                .define('#', Items.IRON_INGOT)
                .define('G', ModTags.Items.LOST_SOUL)
                .define('M', Blocks.IRON_BLOCK)
                .define('S', ConventionalItemTags.WOODEN_RODS)
                .pattern("S M")
                .pattern("SG#")
                .pattern(" MM")
                .unlockedBy("has_lost_soul", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LOST_SOUL).build()))
                .save(recipeExporter);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, GunRegistry.HUNTER_PISTOL)
                .define('#', Items.IRON_INGOT)
                .define('G', ModTags.Items.LOST_SOUL)
                .define('S', ConventionalItemTags.WOODEN_RODS)
                .pattern(" ##")
                .pattern("SG#")
                .pattern("S  ")
                .unlockedBy("has_lost_soul", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LOST_SOUL).build()))
                .save(recipeExporter);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, GunRegistry.GATLING_GUN)
                .define('#', Items.IRON_INGOT)
                .define('G', ModTags.Items.LOST_SOUL)
                .define('M', Blocks.IRON_BLOCK)
                .define('S', ConventionalItemTags.WOODEN_RODS)
                .pattern("S #")
                .pattern("SG#")
                .pattern(" #M")
                .unlockedBy("has_lost_soul", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LOST_SOUL).build()))
                .save(recipeExporter);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, GunRegistry.BLUNDERBUSS)
                .define('#', Blocks.IRON_BLOCK)
                .define('G', ModTags.Items.LOST_SOUL)
                .define('S', ConventionalItemTags.WOODEN_RODS)
                .define('i', Items.IRON_INGOT)
                .pattern(" i#")
                .pattern("SGi")
                .pattern("S i")
                .unlockedBy("has_lost_soul", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LOST_SOUL).build()))
                .save(recipeExporter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ItemRegistry.SILVER_BULLET, 10)
                .requires(ModTags.Items.SILVER_INGOTS)
                .requires(ModTags.Items.LOST_SOUL)
                .requires(Items.GUNPOWDER)
                .unlockedBy("has_lost_soul", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LOST_SOUL).build()))
                .save(recipeExporter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ItemRegistry.SILVER_BULLET, 3)
                .requires(Items.IRON_INGOT)
                .requires(ModTags.Items.LOST_SOUL)
                .requires(Items.GUNPOWDER)
                .unlockedBy("has_lost_soul", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LOST_SOUL).build()))
                .save(recipeExporter, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "silver_bullet_iron_ingot"));
    }
}