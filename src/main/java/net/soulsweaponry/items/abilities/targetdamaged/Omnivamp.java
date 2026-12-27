package net.soulsweaponry.items.abilities.targetdamaged;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.posthit.LifeSteal;

import java.util.List;

public class Omnivamp extends LifeSteal {

    public Omnivamp(float baseHeal, float bonusHealPerLvl, int minCooldown, int cooldown, int reducedCooldownPerLvl) {
        super(baseHeal, bonusHealPerLvl, minCooldown, cooldown, reducedCooldownPerLvl);
    }

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {}

    @Override
    public boolean onTargetDamaged(DamageSource source, float amount, ItemStack stack, LivingEntity target) {
        if (source.getEntity() instanceof LivingEntity attacker) {
            this.checkAndHeal(stack, attacker);
        }
        return true;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.omnivamp").withStyle(ChatFormatting.DARK_RED),
                Component.translatable("tooltip.soulsweapons.omnivamp.1").withStyle(ChatFormatting.GRAY)
        );
    }
}
