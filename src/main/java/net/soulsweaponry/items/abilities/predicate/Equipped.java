package net.soulsweaponry.items.abilities.predicate;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;

import java.util.List;

/**
 * Prevents calls by the item if it isn't equipped in the right slot.
 * Mainly used by armor items.
 * @param slot equipment slot to only allow the item to activate in
 */
public record Equipped(EquipmentSlot slot) implements IAbility {

    public static final Equipped HEAD_SLOT = new Equipped(EquipmentSlot.HEAD);
    public static final Equipped CHEST_SLOT = new Equipped(EquipmentSlot.CHEST);
    public static final Equipped LEGGINGS_SLOT = new Equipped(EquipmentSlot.LEGS);
    public static final Equipped FEET_SLOT = new Equipped(EquipmentSlot.FEET);

    @Override
    public boolean preventUsePredicate(ItemStack stack, Player user) {
        return !ItemStack.isSameItem(stack, user.getItemBySlot(this.slot));
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of();
    }
}
