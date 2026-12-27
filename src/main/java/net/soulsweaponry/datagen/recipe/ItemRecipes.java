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
import net.minecraft.world.item.crafting.Ingredient;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.registry.ArmorRegistry;
import net.soulsweaponry.registry.BlockRegistry;
import net.soulsweaponry.registry.ItemRegistry;
import net.soulsweaponry.util.ModTags;

public class ItemRecipes {

    public static void generateRecipes(RecipeOutput recipeExporter) {
        // Misc. items
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.CHUNGUS_DISC)
                .define('#', ItemRegistry.CHUNGUS_EMERALD)
                .pattern("###")
                .pattern("# #")
                .pattern("###")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.CHUNGUS_EMERALD).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.FALLEN_ICON_DISC)
                .define('#', ItemRegistry.MOONSTONE)
                .pattern("###")
                .pattern("# #")
                .pattern("###")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.MOONSTONE).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.DRAUGR_BOSS_DISC)
                .define('#', ItemRegistry.MOONSTONE)
                .define('X', Items.BONE)
                .pattern("#X#")
                .pattern("X X")
                .pattern("#X#")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.MOONSTONE).build()))
                .save(recipeExporter);
        /*ShapedRecipeJsonBuilder.create(RecipeCategory.MISC, ItemRegistry.FRENZIED_SHADE_DISC)
                .input('#', ItemRegistry.MOONSTONE)
                .input('X', ItemRegistry.LOST_SOUL)
                .pattern("#X#")
                .pattern("X X")
                .pattern("#X#")
                .criterion("has_item", RecipeProvider.conditionsFromItemPredicates(ItemPredicate.Builder.create()
                        .items(ItemRegistry.MOONSTONE).build()))
                .offerTo(recipeExporter);*/
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.IRON_SKULL)
                .define('Y', ModTags.Items.LOST_SOUL)
                .define('I', Items.BONE)
                .define('X', ConventionalItemTags.IRON_INGOTS)
                .pattern("XIX")
                .pattern("IYI")
                .pattern("XIX")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LOST_SOUL).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, Items.SOUL_LANTERN)
                .define('#', Items.IRON_NUGGET)
                .define('X', ModTags.Items.LOST_SOUL)
                .pattern("###")
                .pattern("#X#")
                .pattern("###")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LOST_SOUL).build()))
                .save(recipeExporter, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "soul_lantern_lost_soul"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.SOUL_INGOT)
                .define('C', ConventionalItemTags.IRON_INGOTS)
                .define('#', ModTags.Items.LOST_SOUL)
                .pattern(" # ")
                .pattern("#C#")
                .pattern(" # ")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LOST_SOUL).build()))
                .save(recipeExporter);
        // Moonstone tools
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ItemRegistry.MOONSTONE_AXE)
                .define('/', ConventionalItemTags.WOODEN_RODS)
                .define('#', ItemRegistry.MOONSTONE)
                .define('i', ItemRegistry.VERGLAS)
                .pattern("## ")
                .pattern("#i ")
                .pattern(" / ")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.MOONSTONE).build()))
                .save(recipeExporter, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "moonstone_axe_left"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ItemRegistry.MOONSTONE_AXE)
                .define('/', ConventionalItemTags.WOODEN_RODS)
                .define('#', ItemRegistry.MOONSTONE)
                .define('i', ItemRegistry.VERGLAS)
                .pattern(" ##")
                .pattern(" i#")
                .pattern(" / ")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.MOONSTONE).build()))
                .save(recipeExporter, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "moonstone_axe_right"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ItemRegistry.MOONSTONE_HOE)
                .define('/', ConventionalItemTags.WOODEN_RODS)
                .define('#', ItemRegistry.MOONSTONE)
                .define('i', ItemRegistry.VERGLAS)
                .pattern(" ##")
                .pattern(" i ")
                .pattern(" / ")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.MOONSTONE).build()))
                .save(recipeExporter, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "moonstone_hoe_right"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ItemRegistry.MOONSTONE_HOE)
                .define('/', ConventionalItemTags.WOODEN_RODS)
                .define('#', ItemRegistry.MOONSTONE)
                .define('i', ItemRegistry.VERGLAS)
                .pattern("## ")
                .pattern(" i ")
                .pattern(" / ")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.MOONSTONE).build()))
                .save(recipeExporter, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "moonstone_hoe_left"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ItemRegistry.MOONSTONE_PICKAXE)
                .define('/', ConventionalItemTags.WOODEN_RODS)
                .define('#', ItemRegistry.MOONSTONE)
                .define('i', ItemRegistry.VERGLAS)
                .pattern("###")
                .pattern(" i ")
                .pattern(" / ")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.MOONSTONE).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ItemRegistry.MOONSTONE_SHOVEL)
                .define('/', ConventionalItemTags.WOODEN_RODS)
                .define('#', ItemRegistry.MOONSTONE)
                .define('i', ItemRegistry.VERGLAS)
                .pattern(" # ")
                .pattern(" i ")
                .pattern(" / ")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.MOONSTONE).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ItemRegistry.MOONSTONE_RING)
                .define('D', ItemRegistry.ARKENSTONE)
                .define('i', ConventionalItemTags.IRON_INGOTS)
                .pattern("Di ")
                .pattern("i i")
                .pattern(" i ")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.ARKENSTONE).build()))
                .save(recipeExporter, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "moonstone_ring_left"));
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ItemRegistry.MOONSTONE_RING)
                .define('D', ItemRegistry.ARKENSTONE)
                .define('i', ConventionalItemTags.IRON_INGOTS)
                .pattern(" iD")
                .pattern("i i")
                .pattern(" i ")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.ARKENSTONE).build()))
                .save(recipeExporter, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "moonstone_ring_right"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ItemRegistry.BOSS_COMPASS)
                .define('#', ItemRegistry.MOONSTONE)
                .define('X', Items.COMPASS)
                .pattern("###")
                .pattern("#X#")
                .pattern("###")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.MOONSTONE).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ItemRegistry.SKOFNUNG_STONE)
                .define('C', ItemRegistry.MOONSTONE)
                .define('#', ModTags.Items.LOST_SOUL)
                .define('D', ItemRegistry.VERGLAS)
                .pattern("#C#")
                .pattern("CDC")
                .pattern("#C#")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.VERGLAS).build()))
                .save(recipeExporter);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ItemRegistry.CHAOS_ORB)
                .requires(ItemRegistry.ESSENCE_OF_LUMINESCENCE)
                .requires(ItemRegistry.WITHERED_DEMON_HEART)
                .requires(ItemRegistry.ARKENSTONE)
                .requires(ArmorRegistry.CHAOS_CROWN)
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.ESSENCE_OF_LUMINESCENCE).build()))
                .save(recipeExporter);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ItemRegistry.DEMON_CHUNK)
                .requires(ItemRegistry.MOLTEN_DEMON_HEART, 4)
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.DEMON_HEART).build()))
                .save(recipeExporter);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.PURPLE_DYE)
                .requires(BlockRegistry.HYDRANGEA)
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(BlockRegistry.HYDRANGEA).build()))
                .save(recipeExporter, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "hydrangea_dye"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.PURPLE_DYE, 2)
                .requires(BlockRegistry.OLEANDER)
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(BlockRegistry.OLEANDER).build()))
                .save(recipeExporter, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "oleander_dye"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ItemRegistry.MOONSTONE, 9)
                .requires(BlockRegistry.MOONSTONE_BLOCK)
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.MOONSTONE).build()))
                .save(recipeExporter);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ItemRegistry.VERGLAS, 9)
                .requires(BlockRegistry.VERGLAS_BLOCK)
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.VERGLAS).build()))
                .save(recipeExporter);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ItemRegistry.CHUNGUS_EMERALD, 9)
                .requires(BlockRegistry.CHUNGUS_EMERALD_BLOCK)
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.CHUNGUS_EMERALD).build()))
                .save(recipeExporter);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.GLASS_VIAL, 5)
                .define('#', Items.GLASS)
                .pattern("# #")
                .pattern("# #")
                .pattern(" # ")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(Items.GLASS).build()))
                .save(recipeExporter);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.PAPER, 1)
                .requires(ItemRegistry.BLOOD_VIAL_RECIPE_PAGE)
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ItemRegistry.BLOOD_VIAL_RECIPE_PAGE).build()))
                .save(recipeExporter, "special_page_to_paper");
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.TWINKLING_TITANITE, 1)
                .define('#', ItemRegistry.MOONSTONE)
                .define('S', ModTags.Items.LORD_SOUL)
                .define('V', ItemRegistry.VERGLAS)
                .pattern(" #V")
                .pattern("#S#")
                .pattern("V# ")
                .unlockedBy("has_item", RecipeProvider.inventoryTrigger(ItemPredicate.Builder.item()
                        .of(ModTags.Items.LORD_SOUL).build()))
                .save(recipeExporter);

        WeaponRecipeProvider.smeltingRecipe(Ingredient.of(ItemRegistry.DEMON_CHUNK), ItemRegistry.CRIMSON_INGOT, 0.1f, 200, ItemRegistry.DEMON_HEART, recipeExporter);
        WeaponRecipeProvider.smeltingRecipe(Ingredient.of(Items.SOUL_SAND), ItemRegistry.LOST_SOUL, 0.1f, 200, Items.SOUL_SAND, recipeExporter);
        WeaponRecipeProvider.smeltingRecipe(Ingredient.of(ModTags.Items.DEMON_HEARTS), ItemRegistry.MOLTEN_DEMON_HEART, 0.1f, 200, ModTags.Items.DEMON_HEARTS, recipeExporter);
        WeaponRecipeProvider.smeltingRecipe(Ingredient.of(ItemRegistry.WITHERED_DEMON_HEART), Items.NETHERITE_INGOT, 10f, 500, ItemRegistry.WITHERED_DEMON_HEART, recipeExporter, "smelt_withered_demon_heart");
    }
}