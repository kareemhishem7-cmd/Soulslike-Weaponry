package net.soulsweaponry.items.abilities.bonusdamage;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.item.ItemStack;

public class UndeadBonus extends EntityTagBonus {

    public UndeadBonus(float baseBonusDamage, float bonusDamagePerLvl) {
        super(EntityTypeTags.UNDEAD, baseBonusDamage, bonusDamagePerLvl);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        float amount = this.getTotalBonus(stack);
        return List.of(
                Component.translatable("tooltip.soulsweapons.righteous").withStyle(ChatFormatting.GOLD),
                Component.translatable("tooltip.soulsweapons.righteous.description.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.righteous.description.2", String.format("%.1f", amount)).withStyle(ChatFormatting.DARK_GRAY)
        );
    }
}
