package net.soulsweaponry.items.abilities.stoppedusing;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class SkywardStrikes extends ShootMoonlight {

    public SkywardStrikes(int projectileAmount, float bonusProjectilesPerLvl, float speed, float damage, float bonusDamagePerLvl) {
        super(projectileAmount, bonusProjectilesPerLvl, speed, damage, bonusDamagePerLvl);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        List<Component> tooltip = new ArrayList<>(super.getTooltipAbilities(stack));
        tooltip.set(0, Component.translatable("tooltip.soulsweapons.skyward_strikes").withStyle(ChatFormatting.AQUA));
        return tooltip;
    }
}
