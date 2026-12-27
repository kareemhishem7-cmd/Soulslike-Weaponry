package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public class LifeSteal implements IAbility {

    public final float baseHeal;
    public final float bonusHealPerLvl;
    public final int minCooldown;
    public final int cooldown;
    public final int reducedCooldownPerLvl;

    public LifeSteal(float baseHeal, float bonusHealPerLvl, int minCooldown, int cooldown, int reducedCooldownPerLvl) {
        this.baseHeal = baseHeal;
        this.bonusHealPerLvl = bonusHealPerLvl;
        this.minCooldown = minCooldown;
        this.cooldown = cooldown;
        this.reducedCooldownPerLvl = reducedCooldownPerLvl;
    }

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        this.checkAndHeal(stack, attacker);
    }

    public void checkAndHeal(ItemStack stack, LivingEntity attacker) {
        if (attacker instanceof Player player && !this.isCoolingDown(player, stack) && attacker.getHealth() < attacker.getMaxHealth()) {
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            attacker.heal(this.baseHeal + this.bonusHealPerLvl * lvl);
            this.applyItemCooldown(stack.getItem(), player, Math.max(this.minCooldown, this.cooldown - this.reducedCooldownPerLvl * lvl));
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.life_steal").withStyle(ChatFormatting.DARK_RED),
                Component.translatable("tooltip.soulsweapons.life_steal.1").withStyle(ChatFormatting.GRAY)
        );
    }
}
