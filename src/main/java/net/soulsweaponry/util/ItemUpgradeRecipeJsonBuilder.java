package net.soulsweaponry.util;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.soulsweaponry.recipe.ItemUpgradeRecipe;

/**
 * Builder that serializes to:
 * {
 *   "type": "soulsweapons:smithing_item_upgrade",
 *   "template": { ... },
 *   "base": { ... },
 *   "addition": { ... },
 *   "primaryBonus": <float>, // Often used as melee damage, ranged damage, armor bonus, etc.
 *   "secondaryBonus": <float> // Often used as attack speed, draw haste, armor toughness, mining efficiency, etc.
 *   "fallback": <boolean> // True if other upgrade recipes should be prioritized over this one
 *      // (i.e. upgrade for diamond sword specifically should be chosen over generic tag recipes)
 * }
 */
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

    /** Convenience: items everywhere */
    public static ItemUpgradeRecipeJsonBuilder create(ItemLike template, ItemLike base, ItemLike addition, RecipeCategory category, float primaryBonus, float secondaryBonus) {
        return create(Ingredient.of(template), Ingredient.of(base), Ingredient.of(addition), category, primaryBonus, secondaryBonus, false);
    }

    /** Convenience: items everywhere */
    public static ItemUpgradeRecipeJsonBuilder create(ItemLike template, ItemLike base, ItemLike addition, RecipeCategory category, float primaryBonus, float secondaryBonus, boolean fallback) {
        return create(Ingredient.of(template), Ingredient.of(base), Ingredient.of(addition), category, primaryBonus, secondaryBonus, fallback);
    }

    /** Convenience: tag for base */
    public static ItemUpgradeRecipeJsonBuilder create(ItemLike template, TagKey<Item> baseTag, ItemLike addition, RecipeCategory category, float primaryBonus, float secondaryBonus, boolean fallback) {
        return create(Ingredient.of(template), Ingredient.of(baseTag), Ingredient.of(addition), category, primaryBonus, secondaryBonus, fallback);
    }

    /** Convenience: tags for base/addition */
    public static ItemUpgradeRecipeJsonBuilder create(ItemLike template, TagKey<Item> baseTag, TagKey<Item> additionTag, RecipeCategory category, float primaryBonus, float secondaryBonus, boolean fallback) {
        return create(Ingredient.of(template), Ingredient.of(baseTag), Ingredient.of(additionTag), category, primaryBonus, secondaryBonus, fallback);
    }

    public ItemUpgradeRecipeJsonBuilder criterion(String name, Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }

    public void offerTo(RecipeOutput exporter, String id) {
        this.offerTo(exporter, ResourceLocation.parse(id));
    }

    public void offerTo(RecipeOutput exporter, ResourceLocation id) {
        validate(id);

        Advancement.Builder adv = exporter.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id))
                .requirements(AdvancementRequirements.Strategy.OR);

        this.criteria.forEach(adv::addCriterion);

        ItemUpgradeRecipe recipe = new ItemUpgradeRecipe(this.template, this.base, this.addition, this.primaryBonus, this.secondaryBonus, this.fallback);
        exporter.accept(id, recipe, adv.build(id.withPrefix("recipes/" + this.category.getFolderName() + "/")));
    }

    private void validate(ResourceLocation id) {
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
