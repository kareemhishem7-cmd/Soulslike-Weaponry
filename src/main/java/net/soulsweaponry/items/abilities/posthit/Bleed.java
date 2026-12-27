package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.entitydata.BleedData;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.EffectRegistry;

import java.util.List;

public record Bleed(int baseBleed, float bonusPerBloodthirstyAmp) implements IAbility {

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        int amp = attacker.hasEffect(EffectRegistry.BLOODTHIRSTY) ? attacker.getEffect(EffectRegistry.BLOODTHIRSTY).getAmplifier() + 1 : 0;
        BleedData.addBleed(target, (int) (this.baseBleed + this.bonusPerBloodthirstyAmp * amp));
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.bleed").withStyle(ChatFormatting.RED),
                Component.translatable("tooltip.soulsweapons.bleed.1", this.baseBleed).withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.bleed.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.bleed.3").withStyle(ChatFormatting.GRAY)
        );
    }
}
