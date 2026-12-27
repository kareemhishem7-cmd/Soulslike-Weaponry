package net.soulsweaponry.items.abilities.statboost;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.entitydata.BleedData;
import net.soulsweaponry.items.abilities.ISharpened;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

/**
 * Grants stat boost and bleed post hit if the weapon is sharpened, meaning the
 * {@link net.soulsweaponry.registry.ComponentRegistry#SHARPENED_STRIKES} is bigger than 0.
 */
public record Sharpened(
        float bonusDamage, float bonusDamagePerLvl,
        float bonusAttackSpeed, float bonusAttackSpeedPerLvl,
        int bleedPostHit, float bonusBleedPerLvl,
        int bleedDuration, int bleedDurationPerLvl,
        int bleedAmp, float bleedAmpPerLvl,
        int maxEmpoweredStrikes
) implements ISharpened {

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (ISharpened.isEmpowered(stack)) {
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            int duration = this.bleedDuration + this.bleedDurationPerLvl * lvl;
            int amp = (int) (this.bleedAmp + this.bleedAmpPerLvl * lvl);
            BleedData.addBleed(target, (int) (this.bleedPostHit + this.bonusBleedPerLvl * lvl));
            target.addEffect(new MobEffectInstance(EffectRegistry.BLEED, duration, amp));
            if (attacker instanceof Player player) {
                if (!this.isCoolingDown(player, stack)) {
                    this.reduceEmpowered(stack, player.level(), attacker);
                    this.applyItemCooldown(stack, player, 5);
                }
            } else {
                this.reduceEmpowered(stack, attacker.level(), attacker);
            }
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        float damage = WeaponUtil.getBaseAttackDamage(stack);
        float attackSpeed = WeaponUtil.getBaseAttackSpeed(stack);
        if (ISharpened.isEmpowered(stack)) {
            damage += this.bonusDamage + this.bonusDamagePerLvl * lvl;
            attackSpeed += this.bonusAttackSpeed + this.bonusAttackSpeedPerLvl * lvl;
        }
        WeaponUtil.modifyStackAttributes(stack, damage, attackSpeed);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.sharpen").withStyle(ChatFormatting.GOLD),
                Component.translatable("tooltip.soulsweapons.sharpen.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.sharpen.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.sharpen.3", ISharpened.getEmpoweredAttacks(stack)).withStyle(ChatFormatting.DARK_GRAY)
        );
    }

    @Override
    public int getMaxEmpoweredStrikes(ItemStack stack) {
        return this.maxEmpoweredStrikes;
    }
}
