package net.soulsweaponry.items.abilities.targetdeath;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.registry.ComponentRegistry;

import java.util.List;
import java.util.Optional;

public class SoulHarvest implements ISoulHarvest {

    @Override
    public void onTargetDeath(DamageSource damageSource, ItemStack stack, LivingEntity target, LivingEntity attacker) {
        this.handleKill(target, stack);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        String kills = String.valueOf(Optional.ofNullable(stack.get(ComponentRegistry.SOULS_HARVESTED)).orElse(0));
        return List.of(
                Component.translatable("tooltip.soulsweapons.soul_trap").withStyle(ChatFormatting.DARK_PURPLE),
                Component.translatable("tooltip.soulsweapons.soul_trap_description").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.soul_trap_kills", kills).withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.collect_1").withStyle(ChatFormatting.DARK_GRAY).withStyle(ChatFormatting.ITALIC),
                Component.translatable("tooltip.soulsweapons.collect_2").withStyle(ChatFormatting.DARK_GRAY).withStyle(ChatFormatting.ITALIC),
                Component.translatable("tooltip.soulsweapons.collect_3").withStyle(ChatFormatting.DARK_GRAY).withStyle(ChatFormatting.ITALIC)
        );
    }
}
