package net.soulsweaponry.items.abilities.predicate;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IHasEssence;
import net.soulsweaponry.registry.ComponentRegistry;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;

public record EssenceNeeded(int maxEssence, boolean acceptWithMoonHerald, int itemLevelForRemoval) implements IHasEssence {

    @Override
    public boolean preventUsePredicate(ItemStack stack, Player user) {
        return !this.hasMaxEssence(stack)
                && !user.isCreative()
                && this.acceptWithMoonHerald
                && !user.hasEffect(EffectRegistry.MOON_HERALD)
                && WeaponUtil.getUpgradeLevel(stack) < this.itemLevelForRemoval;
    }

    @Override
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (WeaponUtil.getUpgradeLevel(stack) < this.itemLevelForRemoval) {
            stack.set(ComponentRegistry.ESSENCE, 0);
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        if (WeaponUtil.getUpgradeLevel(stack) >= this.itemLevelForRemoval) {
            return List.of();
        }
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.translatable("tooltip.soulsweapons.need_essence").withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("tooltip.soulsweapons.need_essence.1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.soulsweapons.need_essence.2").withStyle(ChatFormatting.GRAY));
        if (this.acceptWithMoonHerald) {
            tooltip.add(Component.translatable("tooltip.soulsweapons.need_essence.3").withStyle(ChatFormatting.GRAY));
        }
        return tooltip;
    }

    @Override
    public int getMaxEssence() {
        return this.maxEssence;
    }
}
