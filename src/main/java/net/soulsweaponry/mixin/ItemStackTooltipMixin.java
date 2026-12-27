package net.soulsweaponry.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.SoulsWeaponry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ItemStack.class)
@Environment(EnvType.CLIENT)
public class ItemStackTooltipMixin {

    /**
     * Makes this mod's custom attributes a different color. This is because a new row of attributes would
     * be added instead of adding to existing lines, like instead of +2 and +3 resulting in a single +5, it would be 2 separate
     * rows of +2 and +3 with the same generic name, so to make the distinction clearer the color is different.
     */
    @ModifyArg(
            method = "appendAttributeModifierTooltip",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/text/MutableText;formatted(Lnet/minecraft/util/Formatting;)Lnet/minecraft/text/MutableText;"
            ),
            index = 0
    )
    private ChatFormatting sw$colorUpgradeAttributeTooltip(ChatFormatting original, @Local(argsOnly = true) AttributeModifier mod) {
        ResourceLocation id = mod.id();
        return id != null && SoulsWeaponry.ModId.equals(id.getNamespace()) && id.getPath().contains("upgrade") ? ChatFormatting.AQUA : original;
    }
}
