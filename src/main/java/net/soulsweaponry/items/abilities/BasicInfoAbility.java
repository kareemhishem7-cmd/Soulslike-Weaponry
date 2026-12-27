package net.soulsweaponry.items.abilities;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Ability which doesn't do anything in particular, but needs info on the tooltip.
 * <p>
 * An example is {@link net.soulsweaponry.items.sword.Featherlight} which
 * has high attack speed despite being an ultra heavy weapon, which just means
 * that the attack speed is higher than usual.
 */
public record BasicInfoAbility(List<Component> tooltip) implements IAbility {

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return this.tooltip;
    }
}
