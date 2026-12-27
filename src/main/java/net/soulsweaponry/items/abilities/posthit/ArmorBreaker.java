package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;

import java.util.List;

public record ArmorBreaker(int bonusArmorStackDamage) implements IAbility {

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD,
                EquipmentSlot.CHEST,
                EquipmentSlot.LEGS,
                EquipmentSlot.FEET
        }) {
            ItemStack armorStack = target.getItemBySlot(slot);
            if (!armorStack.isEmpty() && armorStack.isDamageableItem()) {
                armorStack.hurtAndBreak(
                        this.bonusArmorStackDamage,
                        target,
                        slot
                );
            }
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.armor_breaker").withStyle(ChatFormatting.WHITE),
                Component.translatable("tooltip.soulsweapons.armor_breaker.1").withStyle(ChatFormatting.GRAY)
        );
    }
}
