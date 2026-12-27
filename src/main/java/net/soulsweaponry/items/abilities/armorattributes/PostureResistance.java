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
 * @param postureBuildupResistances posture buildup resistances
 * @param basePostureIncrease max posture increase
 */
public record PostureResistance(float[] postureBuildupResistances, float[] basePostureIncrease) implements IAbility {

    @Override
    public void addArmorAttributeModifiers(ItemAttributeModifiers.Builder builder, EquipmentSlot equipmentSlot, EquipmentSlotGroup attributeModifierSlot) {
        if (this.postureBuildupResistances == null || this.basePostureIncrease == null) {
            return;
        }
        AttributeModifier postureBuildup = WeaponUtil.makeAttribute(AttributeRegistry.POSTURE_BUILDUP_RESISTANCE, equipmentSlot, this.postureBuildupResistances);
        AttributeModifier basePostureIncrease = WeaponUtil.makeAttribute(AttributeRegistry.BASE_POSTURE_INCREASE, equipmentSlot, this.basePostureIncrease);
        if (postureBuildup != null) {
            builder.add(AttributeRegistry.POSTURE_BUILDUP_RESISTANCE, postureBuildup, attributeModifierSlot);
        }
        if (basePostureIncrease != null) {
            builder.add(AttributeRegistry.BASE_POSTURE_INCREASE, basePostureIncrease, attributeModifierSlot);
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of();
    }
}
