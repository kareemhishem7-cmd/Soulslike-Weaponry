package net.soulsweaponry.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.recipe.ItemUpgradeRecipe;

public class RecipeSerializerRegistry {

    public static final RecipeSerializer<ItemUpgradeRecipe> SMITHING_ITEM_UPGRADE = register("smithing_item_upgrade", ItemUpgradeRecipe.SERIALIZER);

    public static <T extends Recipe<?>> RecipeSerializer<T> register(String id, RecipeSerializer<T> recipe) {
        return Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, id), recipe);
    }

    public static void init() {}
}
