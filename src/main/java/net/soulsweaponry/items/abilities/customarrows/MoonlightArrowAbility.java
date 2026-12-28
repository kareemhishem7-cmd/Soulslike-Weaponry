package net.soulsweaponry.items.abilities.customarrows;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.entity.projectile.arrow.MoonlightArrow;
import net.soulsweaponry.mixin.PersistentProjectileEntityInvoker;

import java.util.List;

public class MoonlightArrowAbility implements ICustomArrow {

    @Override
    public AbstractArrow getModifiedProjectile(Level world, ItemStack bowStack, ItemStack arrowStack, LivingEntity shooter, AbstractArrow originalArrow) {
        MoonlightArrow projectile = new net.soulsweaponry.entity.projectile.arrow.MoonlightArrow(world, shooter, arrowStack, bowStack);
        ((PersistentProjectileEntityInvoker)projectile).invokeSetPierceLevel((byte) 4);
        projectile.pickup = AbstractArrow.Pickup.ALLOWED;
        return projectile;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.moonlight_arrow").withStyle(ChatFormatting.AQUA),
                Component.translatable("tooltip.soulsweapons.moonlight_arrow.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.moonlight_arrow.2").withStyle(ChatFormatting.GRAY)
        );
    }
}
