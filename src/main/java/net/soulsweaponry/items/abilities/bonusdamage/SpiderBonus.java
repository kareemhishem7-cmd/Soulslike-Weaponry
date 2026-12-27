package net.soulsweaponry.items.abilities.bonusdamage;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.item.ItemStack;

public class SpiderBonus extends EntityTagBonus {

    public SpiderBonus(float baseBonusDamage, float bonusDamagePerLvl) {
        super(EntityTypeTags.ARTHROPOD, baseBonusDamage, bonusDamagePerLvl);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.spiders_bane").withStyle(ChatFormatting.WHITE),
                Component.translatable("tooltip.soulsweapons.spiders_bane.1", this.getTotalBonus(stack)).withStyle(ChatFormatting.GRAY)
        );
    }
}
