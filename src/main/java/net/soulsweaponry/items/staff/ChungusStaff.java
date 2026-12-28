package net.soulsweaponry.items.staff;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.items.ModdedSword;
import net.soulsweaponry.items.abilities.abilitykeybind.BasicKeybindAbility;
import net.soulsweaponry.items.abilities.inventorytick.BasicInventoryTickAbility;
import net.soulsweaponry.items.abilities.use.ShootChungusHeads;
import net.soulsweaponry.items.abilities.useonentity.TameChungus;
import net.soulsweaponry.registry.EffectRegistry;

import java.util.List;

public class ChungusStaff extends ModdedSword {

    private static final BasicInventoryTickAbility CHUNGUS_TONIC_EFFECT = new BasicInventoryTickAbility(
            (stack, world, entity, slot, equipped) -> entity.addEffect(new MobEffectInstance(EffectRegistry.CHUNGUS_TONIC_EFFECT, 120, 0, true, false)),
            List.of(
                    Component.translatable("tooltip.soulsweapons.chungus_infused").withStyle(ChatFormatting.GREEN).withStyle(ChatFormatting.BOLD),
                    Component.translatable("tooltip.soulsweapons.chungus_infused.1").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tooltip.soulsweapons.chungus_infused.2").withStyle(ChatFormatting.GRAY),
                    Component.translatable("tooltip.soulsweapons.chungus_infused.3").withStyle(ChatFormatting.GRAY)
            ), 100
    );
    private static final BasicKeybindAbility BUFF_USER = new BasicKeybindAbility(
            (serverWorld, stack, player) -> {
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED,
                        (int) ConfigConstructor.chungus_staff_buff_haste_duration,  (int) ConfigConstructor.chungus_staff_buff_haste_amp));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,
                        (int) ConfigConstructor.chungus_staff_buff_speed_duration, (int) ConfigConstructor.chungus_staff_buff_speed_amp));
            },
            (clientWorld, stack, player) -> player.playSound(SoundEvents.ENCHANTMENT_TABLE_USE, 1.0F, 1.0F),
            List.of(
                    Component.translatable("tooltip.soulsweapons.chungus_infused.4").withStyle(ChatFormatting.GRAY)
            ), 3,
            (int) ConfigConstructor.chungus_staff_buff_ability_min_cooldown,
            (int) ConfigConstructor.chungus_staff_buff_ability_cooldown,
            (int) ConfigConstructor.chungus_staff_buff_ability_reduced_cooldown_per_level
    );
    private static final TameChungus TAME_CHUNGUS = new TameChungus();
    private static final ShootChungusHeads SHOOT_CHUNGUS_HEADS = new ShootChungusHeads(
            ConfigConstructor.chungus_staff_chungsplosion_projectile_speed,
            (int) ConfigConstructor.chungus_staff_chungsplosion_ticks_before_explosion,
            (int) ConfigConstructor.chungus_staff_chungsplosion_cooldown
    );

    public ChungusStaff(ToolMaterial toolMaterial, Properties settings) {
        super(toolMaterial, (int) ConfigConstructor.chungus_staff_damage, ConfigConstructor.chungus_staff_attack_speed, settings);
        this.addAbility(CHUNGUS_TONIC_EFFECT, BUFF_USER, TAME_CHUNGUS, SHOOT_CHUNGUS_HEADS);
    }

    @Override
    public boolean isDisabled(ItemStack stack) {
        return ConfigConstructor.disable_use_chungus_staff;
    }

    @Override
    public boolean hasCraftingRemainingItem() {
        return true;
    }

    @Override
    public ItemStack getRecipeRemainder(ItemStack stack) {
        return stack.copy();
    }

    @Override
    public List<Component> getAdditionalItemTooltips() {
        return List.of(
                Component.translatable("tooltip.soulsweapons.chungus_staff.1").withStyle(ChatFormatting.DARK_GRAY)
        );
    }
}
