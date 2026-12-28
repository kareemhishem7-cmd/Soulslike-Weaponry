package net.soulsweaponry.items.sword;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.items.UltraHeavyWeapon;
import net.soulsweaponry.items.abilities.abilitykeybind.BasicKeybindAbility;
import net.soulsweaponry.items.abilities.bonusdamage.DragonBonus;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.items.abilities.detonateground.DetonateGroundAttributes;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;
import java.util.Map;

public class HeapOfRawIron extends UltraHeavyWeapon {

    private static final MobEffectInstance[] CALCULATED_FALL_EFFECTS = new MobEffectInstance[] {
            new MobEffectInstance(MobEffects.WITHER, 140, 1)
    };
    private static final DetonateGroundAttributes ATTRIBUTES = new DetonateGroundAttributes(
            ConfigConstructor.heap_of_raw_iron_calculated_fall_base_radius,
            ConfigConstructor.heap_of_raw_iron_calculated_fall_height_increase_radius_modifier,
            ConfigConstructor.heap_of_raw_iron_calculated_fall_target_launch_modifier,
            ConfigConstructor.heap_of_raw_iron_calculated_fall_target_max_launch_power,
            ConfigConstructor.heap_of_raw_iron_calculated_fall_max_radius,
            ConfigConstructor.heap_of_raw_iron_calculated_fall_max_damage,
            ConfigConstructor.heap_of_raw_iron_calculated_fall_height_increase_damage_modifier,
            ConfigConstructor.heap_of_raw_iron_calculated_fall_heal_from_damage_modifier,
            Map.of(ParticleTypes.FLAME, new Vec3(1, 6, 1), ParticleRegistry.DARK_STAR, new Vec3(1, 6, 1)),
            (target, user, fallDistance) -> {
                for (MobEffectInstance effect : CALCULATED_FALL_EFFECTS) {
                    target.addEffect(effect);
                }
            },
            (user, fallDistance, stack) -> {}
    );
    private static final DragonBonus DRAGON_BONUS = new DragonBonus(
            ConfigConstructor.heap_of_raw_iron_dragons_scourge_bonus, ConfigConstructor.heap_of_raw_iron_dragons_scourge_bonus_per_level
    );
    private static final BasicKeybindAbility RAGE = new BasicKeybindAbility(
            (serverWorld, stack, player) -> {
                int lvl = WeaponUtil.getUpgradeLevel(stack);
                player.addEffect(new MobEffectInstance(EffectRegistry.BLOODTHIRSTY,
                        (int) (ConfigConstructor.heap_of_raw_iron_rage_bloodthristy_duration
                                + ConfigConstructor.heap_of_raw_iron_rage_bloodthristy_bonus_duration_per_lvl * lvl),
                        (int) (ConfigConstructor.heap_of_raw_iron_rage_bloodthristy_amp
                                + ConfigConstructor.heap_of_raw_iron_rage_bloodthristy_bonus_amp_per_lvl * lvl)));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,
                        (int) (ConfigConstructor.heap_of_raw_iron_rage_strenth_duration
                                + ConfigConstructor.heap_of_raw_iron_rage_strenth_bonus_duration_per_lvl * lvl),
                        (int) (ConfigConstructor.heap_of_raw_iron_rage_strenth_amp
                                + ConfigConstructor.heap_of_raw_iron_rage_strenth_bonus_amp_per_lvl * lvl)));
            },
            (clientWorld, stack, player) -> player.playSound(SoundEvents.ENDER_DRAGON_GROWL, 0.8f, 1.0F),
            List.of(
                    Component.translatable("tooltip.soulsweapons.rage").withStyle(ChatFormatting.DARK_RED),
                    Component.translatable("tooltip.soulsweapons.rage.1").withStyle(ChatFormatting.GRAY)
            ), 3,
            (int) ConfigConstructor.heap_of_raw_iron_rage_min_cooldown,
            (int) ConfigConstructor.heap_of_raw_iron_rage_cooldown,
            (int) ConfigConstructor.heap_of_raw_iron_rage_reduced_cooldown_per_level
    );

    public HeapOfRawIron(ToolMaterial toolMaterial, Properties settings) {
        super(toolMaterial, (int) ConfigConstructor.heap_of_raw_iron_damage, ConfigConstructor.heap_of_raw_iron_attack_speed, settings, (int) ConfigConstructor.heap_of_raw_iron_posture_loss, ATTRIBUTES);
        this.addAbility(DRAGON_BONUS, RAGE);
    }

    @Override
    public boolean isDisabled(ItemStack stack) {
        return ConfigConstructor.disable_use_heap_of_raw_iron;
    }
}