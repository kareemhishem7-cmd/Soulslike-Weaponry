package net.soulsweaponry.items.abilities.armorattributes;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.AttributeRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

/**
 * Resistances for armor items, feet are at index 0.
 * @param bleedBuildupResistances bleed buildup resistances
 * @param bleedDamageResistances bleed damage resistances
 */
public record BleedResistance(float[] bleedBuildupResistances, float[] bleedDamageResistances) implements IAbility {

    @Override
    public void addArmorAttributeModifiers(ItemAttributeModifiers.Builder builder, EquipmentSlot equipmentSlot, EquipmentSlotGroup attributeModifierSlot) {
        if (this.bleedBuildupResistances == null || this.bleedDamageResistances == null) {
            return;
        }
        AttributeModifier bleedBuildup = WeaponUtil.makeAttribute(AttributeRegistry.BLEED_BUILDUP_RESISTANCE, equipmentSlot, this.bleedBuildupResistances);
        AttributeModifier bleedDamage = WeaponUtil.makeAttribute(AttributeRegistry.BLEED_DAMAGE_RESISTANCE, equipmentSlot, this.bleedDamageResistances);
        if (bleedBuildup != null) {
            builder.add(AttributeRegistry.BLEED_BUILDUP_RESISTANCE, bleedBuildup, attributeModifierSlot);
        }
        if (bleedDamage != null) {
            builder.add(AttributeRegistry.BLEED_DAMAGE_RESISTANCE, bleedDamage, attributeModifierSlot);
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of();
    }
}
