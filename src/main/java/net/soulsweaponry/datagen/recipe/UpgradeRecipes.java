package net.soulsweaponry.datagen.recipe;

import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.registry.GunRegistry;
import net.soulsweaponry.registry.ItemRegistry;
import net.soulsweaponry.util.ItemUpgradeRecipeJsonBuilder;
import net.soulsweaponry.util.ModTags;

import static net.minecraft.data.recipes.RecipeProvider.inventoryTrigger;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class UpgradeRecipes {

    public static void generateRecipes(RecipeOutput recipeExporter) {
        // General upgrading recipes
        createUpgrade(recipeExporter, ModTags.Items.MELEE_ITEM_UPGRADABLES, 1f, 0.05f, true);
        createUpgrade(recipeExporter, ModTags.Items.RANGED_ITEM_UPGRADABLES, 0.4f, 0.1f, true);

        // Armor items (head to feet via tags)
        createUpgrade(recipeExporter, ItemTags.HEAD_ARMOR, 0.6f, 0.6f, true);
        createUpgrade(recipeExporter, ItemTags.CHEST_ARMOR, 1f, 0.6f, true);
        createUpgrade(recipeExporter, ItemTags.LEG_ARMOR, 0.8f, 0.6f, true);
        createUpgrade(recipeExporter, ItemTags.FOOT_ARMOR, 0.6f, 0.6f, true);

        // Guns
        createUpgrade(recipeExporter, GunRegistry.GATLING_GUN, 1, 0f);
        createUpgrade(recipeExporter, GunRegistry.HUNTER_CANNON, 9, 0f);
        createUpgrade(recipeExporter, GunRegistry.BLUNDERBUSS, 2f, 0f);
        createUpgrade(recipeExporter, GunRegistry.HUNTER_PISTOL, 3f, 0f);

        // Mining items
        createUpgrade(recipeExporter, ItemTags.SHOVELS, 1f, 5, true);
        createUpgrade(recipeExporter, ItemTags.AXES, 1.25f, 5, true);
        createUpgrade(recipeExporter, ItemTags.PICKAXES, 1f, 5, true);
        createUpgrade(recipeExporter, ItemTags.HOES, 1f, 5, true);
    }

    /**
     * Create tag recipe. Tag recipes should be marked with fallback = true so that other recipes meant for that item
     * with fallback = false will be prioritized.
     * <p></p>
     * An example of this is with the Gatling Gun item, it is within the RANGED_ITEM_UPGRADABLES tag, but it should
     * prioritize using the upgrade json file meant for itself rather than always defaulting to the tag recipe.
     */
    public static void createUpgrade(RecipeOutput recipeExporter, TagKey<Item> tag, float primaryBonus, float secondaryBonus, boolean fallback) {
        ItemUpgradeRecipeJsonBuilder.create(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, tag, ItemRegistry.TWINKLING_TITANITE, RecipeCategory.COMBAT, primaryBonus, secondaryBonus, fallback)
                .criterion("has_item", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(Items.STICK).build()))
                .offerTo(recipeExporter, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, tag.location().getPath() + "_upgrade"));
    }

    public static void createUpgrade(RecipeOutput recipeExporter, Item item, float primaryBonus, float secondaryBonus) {
        ItemUpgradeRecipeJsonBuilder.create(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, item, ItemRegistry.TWINKLING_TITANITE, RecipeCategory.COMBAT, primaryBonus, secondaryBonus)
                .criterion("has_item", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(Items.STICK).build()))
                .offerTo(recipeExporter, ResourceLocation.parse(item.toString() + "_upgrade"));
    }
}
