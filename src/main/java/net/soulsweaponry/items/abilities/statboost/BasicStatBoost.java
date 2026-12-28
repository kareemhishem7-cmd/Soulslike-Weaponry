package net.soulsweaponry.items.abilities.statboost;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.util.PentaPredicate;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record BasicStatBoost(
        PentaPredicate<ItemStack, Level, Entity, Integer, Boolean> activatePredicate,
        float bonusDamage, float bonusDamagePerLvl,
        float bonusAttackSpeed, float bonusAttackSpeedPerLvl,
        List<Component> tooltip
) implements IAbility {

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        if (world.isClientSide()) {
            return;
        }
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        float damage = WeaponUtil.getBaseAttackDamage(stack);
        float attackSpeed = WeaponUtil.getBaseAttackSpeed(stack);
        if (this.activatePredicate.test(stack, world, entity, slot, selected)) {
            damage += this.bonusDamage + this.bonusDamagePerLvl * lvl;
            attackSpeed += this.bonusAttackSpeed + this.bonusAttackSpeedPerLvl * lvl;
        }
        WeaponUtil.modifyStackAttributes(stack, damage, attackSpeed);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return this.tooltip;
    }
}
