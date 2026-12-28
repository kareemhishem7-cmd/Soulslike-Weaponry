package net.soulsweaponry.util;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.soulsweaponry.recipe.ItemUpgradeRecipe;

public class ItemUpgradeRecipeJsonBuilder {
    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;
    private final RecipeCategory category;
    private final float primaryBonus;
    private final float secondaryBonus;
    private final boolean fallback;

    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();

    private ItemUpgradeRecipeJsonBuilder(Ingredient template, Ingredient base, Ingredient addition, RecipeCategory category, float primaryBonus, float secondaryBonus, boolean fallback) {
        this.template = template;
        this.base = base;
        this.addition = addition;
        this.category = category;
        this.primaryBonus = primaryBonus;
        this.secondaryBonus = secondaryBonus;
        this.fallback = fallback;
    }

    public static ItemUpgradeRecipeJsonBuilder create(Ingredient template, Ingredient base, Ingredient addition, RecipeCategory category, float primaryBonus, float secondaryBonus, boolean fallback) {
        return new ItemUpgradeRecipeJsonBuilder(template, base, addition, category, primaryBonus, secondaryBonus, fallback);
    }

    public static ItemUpgradeRecipeJsonBuilder create(ItemLike template, ItemLike base, ItemLike addition, RecipeCategory category, float primaryBonus, float secondaryBonus) {
        return create(Ingredient.of(template), Ingredient.of(base), Ingredient.of(addition), category, primaryBonus, secondaryBonus, false);
    }

    public static ItemUpgradeRecipeJsonBuilder create(ItemLike template, ItemLike base, ItemLike addition, RecipeCategory category, float primaryBonus, float secondaryBonus, boolean fallback) {
        return create(Ingredient.of(template), Ingredient.of(base), Ingredient.of(addition), category, primaryBonus, secondaryBonus, fallback);
    }

    public static ItemUpgradeRecipeJsonBuilder create(ItemLike template, TagKey<Item> baseTag, ItemLike addition, RecipeCategory category, float primaryBonus, float secondaryBonus, boolean fallback) {
        return create(Ingredient.of(template), Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(baseTag)), Ingredient.of(addition), category, primaryBonus, secondaryBonus, fallback);
    }

    public static ItemUpgradeRecipeJsonBuilder create(ItemLike template, TagKey<Item> baseTag, TagKey<Item> additionTag, RecipeCategory category, float primaryBonus, float secondaryBonus, boolean fallback) {
        return create(Ingredient.of(template), Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(baseTag)), Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(additionTag)), category, primaryBonus, secondaryBonus, fallback);
    }

    public ItemUpgradeRecipeJsonBuilder criterion(String name, Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }

    public void offerTo(RecipeOutput exporter, String id) {
        this.offerTo(exporter, Identifier.parse(id));
    }

    public void offerTo(RecipeOutput exporter, Identifier id) {
        validate(id);
        ResourceKey<Recipe<?>> recipeKey = ResourceKey.create(Registries.RECIPE, id);

        Advancement.Builder adv = exporter.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(recipeKey))
                .rewards(AdvancementRewards.Builder.recipe(recipeKey))
                .requirements(AdvancementRequirements.Strategy.OR);

        this.criteria.forEach(adv::addCriterion);

        ItemUpgradeRecipe recipe = new ItemUpgradeRecipe(this.template, this.base, this.addition, this.primaryBonus, this.secondaryBonus, this.fallback);
        exporter.accept(recipeKey, recipe, adv.build(id.withPrefix("recipes/" + this.category.getFolderName() + "/")));
    }

    private void validate(Identifier id) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + id);
        }
        if (Float.isNaN(this.primaryBonus) || Float.isInfinite(this.primaryBonus)) {
            throw new IllegalStateException("Invalid primaryBonus for recipe " + id + ": " + this.primaryBonus);
        }
        if (Float.isNaN(this.secondaryBonus) || Float.isInfinite(this.secondaryBonus)) {
            throw new IllegalStateException("Invalid secondaryBonus for recipe " + id + ": " + this.secondaryBonus);
        }
    }
}
