package net.soulsweaponry.items.sword;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.items.ModdedSword;
import net.soulsweaponry.items.abilities.stoppedusing.ShootMoonlight;

import java.util.List;

public class MoonlightGreatsword extends ModdedSword {

    private static final ShootMoonlight SHOOT_MOONLIGHT = new ShootMoonlight(
            (int) ConfigConstructor.moonlight_greatsword_projectile_amount,
            ConfigConstructor.moonlight_greatsword_bonus_projectile_amount_per_level,
            ConfigConstructor.moonlight_greatsword_projectile_velocity,
            ConfigConstructor.moonlight_greatsword_projectile_damage,
            ConfigConstructor.moonlight_greatsword_projectile_bonus_damage_per_level
    );

    public MoonlightGreatsword(ToolMaterial toolMaterial, Properties settings) {
        super(toolMaterial, (int) ConfigConstructor.moonlight_greatsword_damage, ConfigConstructor.moonlight_greatsword_attack_speed, settings);
        this.addAbility(SHOOT_MOONLIGHT);
    }

    @Override
    public boolean isDisabled(ItemStack stack) {
        return ConfigConstructor.disable_use_moonlight_greatsword;
    }

    @Override
    public List<Component> getItemLore() {
        return List.of(
                Component.translatable("tooltip.soulsweapons.moonlight_greatsword.part_1").withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.moonlight_greatsword.part_2").withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.moonlight_greatsword.part_3").withStyle(ChatFormatting.DARK_GRAY)
        );
    }
}