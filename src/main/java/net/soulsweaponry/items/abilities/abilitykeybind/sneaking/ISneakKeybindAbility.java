package net.soulsweaponry.items.abilities.abilitykeybind.sneaking;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.client.registry.KeyBindRegistry;
import net.soulsweaponry.items.abilities.abilitykeybind.IKeybindAbility;

import java.util.List;

public interface ISneakKeybindAbility extends IKeybindAbility {

    @Override
    default boolean isSneakAbility() {
        return true;
    }

    @Override
    default List<Component> getBonusAbilityTooltip(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.sneaking_keybind_ability").withStyle(ChatFormatting.DARK_GRAY)
                        .append(KeyBindRegistry.keybindAbility.getTranslatedKeyMessage())
        );
    }
}
