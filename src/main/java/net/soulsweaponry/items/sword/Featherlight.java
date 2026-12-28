package net.soulsweaponry.items.sword;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.items.UltraHeavyWeapon;
import net.soulsweaponry.items.abilities.BasicInfoAbility;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.items.abilities.detonateground.DetonateGroundAttributes;

import java.util.List;
import java.util.Map;

public class Featherlight extends UltraHeavyWeapon {

    private static final MobEffectInstance[] CALCULATED_FALL_EFFECTS = new MobEffectInstance[] {
            new MobEffectInstance(EffectRegistry.BLIGHT, 200, 4),
            new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2)
    };
    private static final DetonateGroundAttributes ATTRIBUTES = new DetonateGroundAttributes(
            ConfigConstructor.featherlight_calculated_fall_base_radius,
            ConfigConstructor.featherlight_calculated_fall_height_increase_radius_modifier,
            ConfigConstructor.featherlight_calculated_fall_target_launch_modifier,
            ConfigConstructor.featherlight_calculated_fall_target_max_launch_power,
            ConfigConstructor.featherlight_calculated_fall_max_radius,
            ConfigConstructor.featherlight_calculated_fall_max_damage,
            ConfigConstructor.featherlight_calculated_fall_height_increase_damage_modifier,
            ConfigConstructor.featherlight_calculated_fall_heal_from_damage_modifier,
            Map.of(ParticleRegistry.PURPLE_FLAME, new Vec3(1, 6, 1)),
            (target, user, fallDistance) -> {
                for (MobEffectInstance effect : CALCULATED_FALL_EFFECTS) {
                    target.addEffect(effect);
                }
            },
            (user, fallDistance, stack) -> {}
    );
    private static final BasicInfoAbility LIGHT_WEAPON = new BasicInfoAbility(List.of(
            Component.translatable("tooltip.soulsweapons.featherlight").withStyle(ChatFormatting.LIGHT_PURPLE),
            Component.translatable("tooltip.soulsweapons.featherlight.1").withStyle(ChatFormatting.GRAY)
    ));

    public Featherlight(ToolMaterial toolMaterial, Properties settings) {
        super(toolMaterial, (int) ConfigConstructor.featherlight_damage, ConfigConstructor.disable_use_featherlight ?
                1f : ConfigConstructor.featherlight_attack_speed, settings, (int) ConfigConstructor.featherlight_posture_loss, ATTRIBUTES);
        this.addAbility(LIGHT_WEAPON);
    }

    @Override
    public boolean isDisabled(ItemStack stack) {
        return ConfigConstructor.disable_use_featherlight;
    }
}