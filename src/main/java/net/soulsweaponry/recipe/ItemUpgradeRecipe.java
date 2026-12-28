package net.soulsweaponry.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.registry.ComponentRegistry;
import net.soulsweaponry.registry.RecipeSerializerRegistry;
import net.soulsweaponry.util.UpgradeUtil;

import java.util.List;
import java.util.Optional;

public record ItemUpgradeRecipe(Ingredient template, Ingredient base, Ingredient addition, float primaryBonus, float secondaryBonus, boolean fallback) implements SmithingRecipe {

    public static final MapCodec<ItemUpgradeRecipe> CODEC = RecordCodecBuilder.mapCodec(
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

    public static final StreamCodec<RegistryFriendlyByteBuf, ItemUpgradeRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, ItemUpgradeRecipe::template,
                    Ingredient.CONTENTS_STREAM_CODEC, ItemUpgradeRecipe::base,
                    Ingredient.CONTENTS_STREAM_CODEC, ItemUpgradeRecipe::addition,
                    ByteBufCodecs.FLOAT, ItemUpgradeRecipe::primaryBonus,
                    ByteBufCodecs.FLOAT, ItemUpgradeRecipe::secondaryBonus,
                    ByteBufCodecs.BOOL, ItemUpgradeRecipe::fallback,
                    ItemUpgradeRecipe::new
            );

    public static final RecipeSerializer<ItemUpgradeRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    @Override
    public Optional<Ingredient> templateIngredient() {
        return Optional.of(this.template);
    }

    @Override
    public Ingredient baseIngredient() {
        return this.base;
    }

    @Override
    public Optional<Ingredient> additionIngredient() {
        return Optional.of(this.addition);
    }

    public boolean isTemplateIngredient(ItemStack stack) {
        return this.template.test(stack);
    }

    public boolean isBaseIngredient(ItemStack stack) {
        return this.base.test(stack);
    }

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
        if (world instanceof ServerLevel serverLevel) {
            RecipeManager manager = serverLevel.recipeAccess();
            for (RecipeHolder<?> entry : manager.getRecipes()) {
                Recipe<?> recipe = entry.value();
                if (recipe == this) {
                    continue;
                }
                if (recipe instanceof ItemUpgradeRecipe other && !other.fallback()) {
                    if (other.template().test(input.template())
                            && other.base().test(input.base())
                            && other.addition().test(input.addition())) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input) {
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

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.createFromOptionals(List.of(Optional.of(this.template), Optional.of(this.base), Optional.of(this.addition)));
    }

    @Override
    public RecipeSerializer<? extends SmithingRecipe> getSerializer() {
        return RecipeSerializerRegistry.SMITHING_ITEM_UPGRADE;
    }
}
