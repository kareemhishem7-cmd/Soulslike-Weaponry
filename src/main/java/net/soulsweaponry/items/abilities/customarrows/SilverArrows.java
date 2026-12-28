package net.soulsweaponry.items.abilities.customarrows;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.entity.projectile.arrow.SilverArrow;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record SilverArrows(int postureLoss, float postureLossPerLvl, float undeadBonus, float undeadBonusPerLvl) implements ICustomArrow {

    @Override
    public AbstractArrow getModifiedProjectile(Level world, ItemStack bowStack, ItemStack arrowStack, LivingEntity shooter, AbstractArrow originalArrow) {
        SilverArrow arrow = new SilverArrow(shooter, world, arrowStack, bowStack);
        arrow.setBonusUndeadDamage(this.getUndeadBonus(bowStack));
        arrow.setPostureLoss(this.getPostureLoss(bowStack));
        return arrow;
    }

    public int getPostureLoss(ItemStack stack) {
        return (int) (this.postureLoss + this.postureLossPerLvl * WeaponUtil.getUpgradeLevel(stack));
    }

    public float getUndeadBonus(ItemStack stack) {
        return this.undeadBonus + this.undeadBonusPerLvl * WeaponUtil.getUpgradeLevel(stack);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.silver_arrows").withStyle(ChatFormatting.LIGHT_PURPLE),
                Component.translatable("tooltip.soulsweapons.silver_arrows.1", this.getPostureLoss(stack)).withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.silver_arrows.2", String.format("%.1f", this.getUndeadBonus(stack))).withStyle(ChatFormatting.GRAY)
        );
    }
}
