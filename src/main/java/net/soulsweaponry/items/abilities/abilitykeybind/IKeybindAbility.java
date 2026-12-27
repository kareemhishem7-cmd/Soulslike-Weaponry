package net.soulsweaponry.items.abilities.abilitykeybind;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.client.registry.KeyBindRegistry;
import net.soulsweaponry.items.abilities.IAbility;

import java.util.List;

public interface IKeybindAbility extends IAbility {

    @Override
    default boolean isKeybindAbility() {
        return true;
    }

    @Override
    default List<Component> getBonusAbilityTooltip(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.keybind_ability").withStyle(ChatFormatting.DARK_GRAY)
                        .append(KeyBindRegistry.keybindAbility.getTranslatedKeyMessage())
        );
    }
}
