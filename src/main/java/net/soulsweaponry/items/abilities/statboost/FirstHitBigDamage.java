package net.soulsweaponry.items.abilities.statboost;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.util.TriPredicate;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record FirstHitBigDamage(
        float bonusDamage, float bonusDamagePerLvl,
        int minCooldown, int cooldown, int reducedCooldownPerLvl,
        TriPredicate<Level, Player, ItemStack> reducedCooldownPredicate, float cooldownModWhenPredicate
) implements IAbility {

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        if (entity instanceof Player player) {
            float damage = WeaponUtil.getBaseAttackDamage(stack);
            float attackSpeed = WeaponUtil.getBaseAttackSpeed(stack);
            if (!this.isCoolingDown(player, stack)) {
                damage += this.bonusDamage;
            }
            WeaponUtil.modifyStackAttributes(stack, damage, attackSpeed);
        }
    }

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player) {
            if (!this.isCoolingDown(player, stack)) {
                this.applyItemCooldown(stack, player, this.cooldown(player.level(), player, stack));
            }
        }
    }

    private int cooldown(Level world, Player player, ItemStack stack) {
        int cd = this.cooldown - this.reducedCooldownPerLvl * WeaponUtil.getUpgradeLevel(stack);
        if (this.reducedCooldownPredicate.test(world, player, stack)) {
            cd = (int) (cd * this.cooldownModWhenPredicate);
        }
        return Math.max(this.minCooldown, cd);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.doom").withStyle(ChatFormatting.RED),
                Component.translatable("tooltip.soulsweapons.doom.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.doom.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.doom.3").withStyle(ChatFormatting.GRAY)
        );
    }
}
