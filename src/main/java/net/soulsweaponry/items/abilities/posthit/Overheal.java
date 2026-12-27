package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record Overheal(int baseAbsorptionAmp, float bonusAmpPerLvl, int baseDuration, float bonusDurationPerLvl, int minCooldown, int cooldown, int reducedCooldownPerLvl) implements IAbility {

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && attacker.getHealth() >= attacker.getMaxHealth() && !this.isCoolingDown(player, stack)) {
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            int duration = (int) (this.baseDuration + this.bonusDurationPerLvl * lvl);
            int amp = (int) (this.baseAbsorptionAmp + this.bonusAmpPerLvl * lvl);
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, duration, amp));
            this.applyItemCooldown(stack.getItem(), player, Math.max(this.minCooldown, this.cooldown - this.reducedCooldownPerLvl * lvl));
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.overheal").withStyle(ChatFormatting.GOLD),
                Component.translatable("tooltip.soulsweapons.overheal.1").withStyle(ChatFormatting.GRAY)
        );
    }
}
