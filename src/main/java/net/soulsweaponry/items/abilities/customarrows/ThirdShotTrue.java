package net.soulsweaponry.items.abilities.customarrows;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entity.projectile.arrow.TrueDamageArrow;
import net.soulsweaponry.registry.ComponentRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;

public record ThirdShotTrue(
        float trueDamage, float bonusTrueDamagePerLvl, String useAction,
        int stacksAddedPerShot, float bonusStacksPerLvl, int maxStacksUntilTrigger
) implements ICustomArrow {

    @Override
    public AbstractArrow getModifiedProjectile(Level world, ItemStack bowStack, ItemStack arrowStack, LivingEntity shooter, AbstractArrow originalArrow) {
        Integer firedShots = bowStack.get(ComponentRegistry.KRAKEN_SLAYER_SHOTS_COUNTER);
        int lvl = WeaponUtil.getUpgradeLevel(bowStack);
        int stacksPerShot = this.getStacksAddedPerShot(lvl);
        if (firedShots != null) {
            if (firedShots >= this.maxStacksUntilTrigger) {
                TrueDamageArrow projectile = new TrueDamageArrow(world, shooter, arrowStack, bowStack);
                projectile.setTrueDamage(this.getTrueDamage(lvl));
                projectile.setBaseDamage(originalArrow.getBaseDamage());
                bowStack.set(ComponentRegistry.KRAKEN_SLAYER_SHOTS_COUNTER, stacksPerShot);
                return projectile;
            } else {
                bowStack.set(ComponentRegistry.KRAKEN_SLAYER_SHOTS_COUNTER, firedShots + stacksPerShot);
            }
        } else {
            bowStack.set(ComponentRegistry.KRAKEN_SLAYER_SHOTS_COUNTER, stacksPerShot);
        }
        return null;
    }

    public float getTrueDamage(int lvl) {
        return this.trueDamage + this.bonusTrueDamagePerLvl * lvl;
    }

    public int getStacksAddedPerShot(int lvl) {
        return (int) (this.stacksAddedPerShot + this.bonusStacksPerLvl * lvl);
    }

    @Override
    public ItemUseAnimation getUseAction() {
        for (ItemUseAnimation action : ItemUseAnimation.values()) {
            if (action.toString().equals(this.useAction)) {
                return action;
            }
        }
        return ItemUseAnimation.SPEAR;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.translatable("tooltip.soulsweapons.third_shot").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.soulsweapons.third_shot.1", this.getStacksAddedPerShot(lvl),
                this.maxStacksUntilTrigger).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.soulsweapons.third_shot.2",
                String.format("%.1f", this.getTrueDamage(lvl))).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.soulsweapons.third_shot.3", String.format("%.0f",
                (1f - ConfigConstructor.kraken_slayer_player_true_damage_taken_modifier) * 100) + "%").withStyle(ChatFormatting.DARK_GRAY));
        return tooltip;
    }
}
