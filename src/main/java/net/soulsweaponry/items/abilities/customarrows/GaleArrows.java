package net.soulsweaponry.items.abilities.customarrows;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.entity.projectile.arrow.ChargedArrow;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record GaleArrows(int speedDuration, float speedDurationPerLvl, int speedAmp, float speedAmpPerLvl) implements ICustomArrow {

    @Override
    public AbstractArrow getModifiedProjectile(Level world, ItemStack bowStack, ItemStack arrowStack, LivingEntity shooter, AbstractArrow originalArrow) {
        int lvl = WeaponUtil.getUpgradeLevel(bowStack);
        shooter.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, (int) (this.speedDuration + this.speedDurationPerLvl * lvl), (int) (this.speedAmp + this.speedAmpPerLvl * lvl)));
        return new ChargedArrow(world, shooter, arrowStack, bowStack, false);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.gale_arrows").withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC),
                Component.translatable("tooltip.soulsweapons.gale_arrows.1").withStyle(ChatFormatting.GRAY)
        );
    }
}
