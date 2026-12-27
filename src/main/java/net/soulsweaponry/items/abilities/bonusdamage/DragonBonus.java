package net.soulsweaponry.items.abilities.bonusdamage;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.util.ModTags;

import java.util.List;

public class DragonBonus extends EntityTagBonus {

    public DragonBonus(float baseBonusDamage, float bonusDamagePerLvl) {
        super(ModTags.Entities.DRAGONS, baseBonusDamage, bonusDamagePerLvl);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        float amount = this.getTotalBonus(stack);
        return List.of(
                Component.translatable("tooltip.soulsweapons.dragons_bane").withStyle(ChatFormatting.DARK_PURPLE),
                Component.translatable("tooltip.soulsweapons.dragons_bane.1", String.format("%.1f", amount)).withStyle(ChatFormatting.GRAY)
        );
    }
}
