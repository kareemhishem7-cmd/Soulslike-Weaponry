package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.ChainLightning;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record ChainLightningAbility(float baseRange, float bonusRangePerLvl, float baseDamage, float bonusDamagePerLvl) implements IAbility {

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        float radius = this.baseRange + this.bonusRangePerLvl * lvl;
        float damage = this.baseDamage + this.bonusDamagePerLvl * lvl;
        ChainLightning.trigger(attacker.level(), target, attacker, damage, radius);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.chain_lightning").withStyle(ChatFormatting.AQUA),
                Component.translatable("tooltip.soulsweapons.chain_lightning.1").withStyle(ChatFormatting.GRAY)
        );
    }
}
