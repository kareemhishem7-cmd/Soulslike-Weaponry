package net.soulsweaponry.items.abilities.predicate;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record FrostMoonNeeded(int itemLevelForRemoval) implements IAbility {

    @Override
    public boolean preventUsePredicate(ItemStack stack, Player user) {
        return !user.hasEffect(EffectRegistry.FROST_MOON) && !user.isCreative() && WeaponUtil.getUpgradeLevel(stack) < this.itemLevelForRemoval;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        if (WeaponUtil.getUpgradeLevel(stack) >= this.itemLevelForRemoval) {
            return List.of();
        }
        return List.of(
                Component.translatable("tooltip.soulsweapons.frost_moon_needed").withStyle(ChatFormatting.DARK_AQUA),
                Component.translatable("tooltip.soulsweapons.frost_moon_needed.1").withStyle(ChatFormatting.GRAY)
        );
    }
}
