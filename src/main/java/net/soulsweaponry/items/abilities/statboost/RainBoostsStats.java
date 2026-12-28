package net.soulsweaponry.items.abilities.statboost;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record RainBoostsStats(float bonusAttackDamage, float bonusAttackSpeed) implements IAbility {

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        if (world.isClientSide()) {
            return;
        }
        float damage = WeaponUtil.getBaseAttackDamage(stack);
        float attackSpeed = WeaponUtil.getBaseAttackSpeed(stack);
        if (world.isRaining()) {
            damage += this.bonusAttackDamage;
            attackSpeed += this.bonusAttackSpeed;
        }
        WeaponUtil.modifyStackAttributes(stack, damage, attackSpeed);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.weatherborn").withStyle(ChatFormatting.BLUE),
                Component.translatable("tooltip.soulsweapons.weatherborn.description.1").withStyle(ChatFormatting.GRAY)
        );
    }
}
