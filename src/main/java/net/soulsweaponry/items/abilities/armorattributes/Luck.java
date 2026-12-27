package net.soulsweaponry.items.abilities.armorattributes;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record Luck(float luck) implements IAbility {

    @Override
    public void addArmorAttributeModifiers(ItemAttributeModifiers.Builder builder, EquipmentSlot equipmentSlot, EquipmentSlotGroup attributeModifierSlot) {
        AttributeModifier luckMod = WeaponUtil.makeAttribute(Attributes.LUCK, equipmentSlot, this.luck);
        builder.add(Attributes.LUCK, luckMod, attributeModifierSlot);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of();
    }
}
