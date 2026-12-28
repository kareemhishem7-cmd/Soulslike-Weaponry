package net.soulsweaponry.items.abilities.statboost;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IHasEssence;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record EssenceBoostStats(float maxDamageBoost, float maxAttackSpeedBoost, int maxEssence) implements IHasEssence {

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        if (world.isClientSide()) {
            return;
        }
        float damage = WeaponUtil.getBaseAttackDamage(stack);
        float attackSpeed = WeaponUtil.getBaseAttackSpeed(stack);
        float per = (float) IHasEssence.getEssence(stack) / this.maxEssence;
        damage += this.maxDamageBoost * per;
        attackSpeed += this.maxAttackSpeedBoost * per;
        WeaponUtil.modifyStackAttributes(stack, damage, attackSpeed);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.essence_boost").withStyle(ChatFormatting.AQUA),
                Component.translatable("tooltip.soulsweapons.essence_boost.1").withStyle(ChatFormatting.GRAY)
        );
    }

    @Override
    public int getMaxEssence() {
        return this.maxEssence;
    }
}
