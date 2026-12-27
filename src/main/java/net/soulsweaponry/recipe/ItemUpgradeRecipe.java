package net.soulsweaponry.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.recipe.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.registry.ComponentRegistry;
import net.soulsweaponry.registry.RecipeSerializerRegistry;
import net.soulsweaponry.util.UpgradeUtil;

public record ItemUpgradeRecipe(Ingredient template, Ingredient base, Ingredient addition, float primaryBonus, float secondaryBonus, boolean fallback) implements SmithingRecipe {

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return this.template.test(stack);
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return this.base.test(stack);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return this.addition.test(stack);
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level world) {
        if (!this.template.test(input.template()) || !this.base.test(input.base()) || !this.addition.test(input.addition())) {
            return false;
        }
        int level = input.base().getOrDefault(ComponentRegistry.ITEM_UPGRADE_LEVEL, 0);
        if (level >= (int) ConfigConstructor.item_upgrading_max_level) {
            return false;
        }
        if (!this.fallback()) {
            return true;
        }
        // If the recipe is a fallback recipe, check if other recipes exist. If one does, use that one, if not then use the fallback recipe.
        RecipeManager manager = world.getRecipeManager();
        for (RecipeHolder<SmithingRecipe> entry : manager.getAllRecipesFor(RecipeType.SMITHING)) {
            SmithingRecipe recipe = entry.value();
            if (recipe == this) {
                continue;
            }
            if (recipe instanceof ItemUpgradeRecipe other && !other.fallback()) {
                // Check if that specific recipe matches the same triple of items
                if (other.template().test(input.template())
                        && other.base().test(input.base())
                        && other.addition().test(input.addition())) {
                    // A specific, non-fallback upgrade exists for this input, this fallback recipe should NOT be used.
                    return false;
                }
            }
        }
        // No specific recipe found, fallback recipe is allowed
        return true;
    }

    @Override
    public ItemStack craft(SmithingRecipeInput input, HolderLookup.Provider lookup) {
        ItemStack out = input.base().copy();
        int prev = out.getOrDefault(ComponentRegistry.ITEM_UPGRADE_LEVEL, 0);
        int nextLevel = Math.min(prev + 1, (int) ConfigConstructor.item_upgrading_max_level);
        applyUpgrades(out, nextLevel);
        return out;
    }

    public void applyUpgrades(ItemStack out, int nextLevel) {
        out.set(ComponentRegistry.ITEM_UPGRADE_LEVEL, nextLevel);
        UpgradeUtil.rebuildUpgradeAttributesForCurrentForm(out, nextLevel, this.primaryBonus(), this.secondaryBonus());
    }

    /**
     * Used for recipe book preview, smithing results depend on inputs,
     * so returning EMPTY is fine.
     */
    @Override
    public ItemStack getResultItem(HolderLookup.Provider registriesLookup) {
        ItemStack[] matches = this.base.getItems();
        return matches.length > 0 ? matches[0].copy() : ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializerRegistry.SMITHING_ITEM_UPGRADE;
    }

    public static class Serializer implements RecipeSerializer<ItemUpgradeRecipe> {
        private static final MapCodec<ItemUpgradeRecipe> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                                Ingredient.CODEC.fieldOf("template").forGetter(recipe -> recipe.template),
                                Ingredient.CODEC.fieldOf("base").forGetter(recipe -> recipe.base),
                                Ingredient.CODEC.fieldOf("addition").forGetter(recipe -> recipe.addition),
                                Codec.FLOAT.fieldOf("primaryBonus").forGetter(ItemUpgradeRecipe::primaryBonus),
                                Codec.FLOAT.fieldOf("secondaryBonus").forGetter(ItemUpgradeRecipe::secondaryBonus),
                                Codec.BOOL.optionalFieldOf("fallback", false).forGetter(ItemUpgradeRecipe::fallback)
                        )
                        .apply(instance, ItemUpgradeRecipe::new)
        );
        private static final StreamCodec<RegistryFriendlyByteBuf, ItemUpgradeRecipe> PACKET_CODEC =
                StreamCodec.composite(
                        Ingredient.CONTENTS_STREAM_CODEC, ItemUpgradeRecipe::template,
                        Ingredient.CONTENTS_STREAM_CODEC, ItemUpgradeRecipe::base,
                        Ingredient.CONTENTS_STREAM_CODEC, ItemUpgradeRecipe::addition,
                        ByteBufCodecs.FLOAT, ItemUpgradeRecipe::primaryBonus,
                        ByteBufCodecs.FLOAT, ItemUpgradeRecipe::secondaryBonus,
                        ByteBufCodecs.BOOL, ItemUpgradeRecipe::fallback,
                        ItemUpgradeRecipe::new
                );

        @Override
        public MapCodec<ItemUpgradeRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ItemUpgradeRecipe> streamCodec() {
            return PACKET_CODEC;
        }
    }
}
