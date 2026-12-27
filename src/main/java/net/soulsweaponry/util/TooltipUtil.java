package net.soulsweaponry.util;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.api.trickweapon.TrickWeaponUtil;
import net.soulsweaponry.client.registry.KeyBindRegistry;
import net.soulsweaponry.items.abilities.IHasAbilities;

import java.util.List;

public class TooltipUtil {

    public static void addAbilityTooltip(TooltipAbilities ability, ItemStack stack, List<Component> tooltip) {
        switch (ability) {
            case TRICK_WEAPON -> {
                Component text = TrickWeaponUtil.getMappedItemName(stack);
                if (text != null) {
                    Item item = stack.getItem();
                    if (IHasAbilities.shouldShowInfo()) {
                        tooltip.add(Component.translatable("tooltip.soulsweapons.trick_weapon").withStyle(ChatFormatting.WHITE));
                        tooltip.add(Component.translatable("tooltip.soulsweapons.trick_weapon.1", IHasAbilities.formatKeybindText(KeyBindRegistry.switchWeapon.getTranslatedKeyMessage())).withStyle(ChatFormatting.GRAY));
                        tooltip.add(Component.translatable("tooltip.soulsweapons.trick_weapon.2", text.copy().withStyle(ChatFormatting.WHITE)).withStyle(ChatFormatting.DARK_GRAY));
                    } else {
                        if (item instanceof IHasAbilities has && has.getAbilities().isEmpty()) {
                            IHasAbilities.addShowInfoText(tooltip);
                        }
                    }
                }
            }
        }
    }

    public enum TooltipAbilities {
        TRICK_WEAPON
    }
}
