package net.soulsweaponry.items.abilities.bonusdamage;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;

import java.util.List;

/**
 * When triggering Posture Break critical hit, deal % more damage.
 * @param percentBonus percent bonus damage, i.e. 100% bonus means the critical strike deals double damage
 *                     (not the initial attack, just the posture damage bonus when triggered is increased)
 */
public record BonusCritHitDamage(double percentBonus) implements IAbility {

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.posture_crit_bonus").withStyle(ChatFormatting.DARK_RED),
                Component.translatable("tooltip.soulsweapons.posture_crit_bonus.1", String.format("%.1f", this.percentBonus * 100) + "%").withStyle(ChatFormatting.GRAY)
        );
    }
}
