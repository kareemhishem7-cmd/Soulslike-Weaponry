package net.soulsweaponry.items.abilities.bonusdamage;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.EffectRegistry;

import java.util.List;

public record AffinityPotency(float damagePerAmp) implements IAbility {

    @Override
    public float getBonusAttackDamage(Entity target, float baseAttackDamage, DamageSource damageSource) {
        if (damageSource.getEntity() instanceof Player player && !player.level().isClientSide() && player.hasEffect(EffectRegistry.POTENCY)) {
            return this.damagePerAmp * (player.getEffect(EffectRegistry.POTENCY).getAmplifier() + 1);
        }
        return 0;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.potency").withStyle(ChatFormatting.DARK_BLUE),
                Component.translatable("tooltip.soulsweapons.potency.1").withStyle(ChatFormatting.GRAY)
        );
    }
}
