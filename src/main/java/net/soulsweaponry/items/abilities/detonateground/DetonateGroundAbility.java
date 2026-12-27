package net.soulsweaponry.items.abilities.detonateground;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Also known as Meteor Strike.
 * @param detonateGroundAttributes parameters for what the ground slam AOE does to targets hit,
 *                                 radius/coverage and damage/knockup
 */
public record DetonateGroundAbility(DetonateGroundAttributes detonateGroundAttributes) implements IAbility, IDetonateGround {

    @Override
    public @NotNull DetonateGroundAttributes getDetonationAttributes() {
        return this.detonateGroundAttributes;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.meteor_strike").withStyle(ChatFormatting.DARK_RED),
                Component.translatable("tooltip.soulsweapons.meteor_strike.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.meteor_strike.2").withStyle(ChatFormatting.GRAY)
        );
    }
}
