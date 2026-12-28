package net.soulsweaponry.items.sword;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.items.ModdedSword;
import net.soulsweaponry.items.abilities.statboost.BasicStatBoost;

import java.util.List;

public class Draugr extends ModdedSword {

    private static final BasicStatBoost NIGHT_BONUS = new BasicStatBoost(
            ((stack, world, entity, slot, selected) -> world.dimensionType().hasSkyLight() && world.isNight()),
            ConfigConstructor.draugr_bonus_damage_at_night,
            ConfigConstructor.draugr_bonus_damage_per_level_at_night,
            ConfigConstructor.draugr_bonus_attack_speed_at_night,
            ConfigConstructor.draugr_bonus_attack_speed_per_level_at_night,
            List.of(
                    Component.translatable("tooltip.soulsweapons.night_prowler").withStyle(ChatFormatting.DARK_AQUA),
                    Component.translatable("tooltip.soulsweapons.night_prowler.1").withStyle(ChatFormatting.GRAY)
            )
    );

    public Draugr(ToolMaterial toolMaterial, Properties settings) {
        super(toolMaterial, (int) ConfigConstructor.draugr_normal_damage, ConfigConstructor.draugr_attack_speed, settings);
        this.addAbility(NIGHT_BONUS);
    }

    @Override
    public boolean isDisabled(ItemStack stack) {
        return ConfigConstructor.disable_use_draugr;
    }

    @Override
    public List<Component> getAdditionalItemTooltips() {
        return List.of(
                Component.translatable("tooltip.soulsweapons.draugr_info.part_1").withStyle(ChatFormatting.DARK_GRAY)
        );
    }
}