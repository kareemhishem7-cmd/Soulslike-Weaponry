package net.soulsweaponry.items.abilities.customarrows;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IAbility;

/**
 * Called in {@link net.soulsweaponry.mixin.ArrowItemMixin} to replace the normal arrow with a custom projectile.
 * This only works if the item extends {@link net.minecraft.world.item.ProjectileWeaponItem} and calls
 * {@link net.minecraft.world.item.ProjectileWeaponItem#createProjectile} to create the arrow entity and is
 * therefore overwritten by the {@link #getModifiedProjectile}.
 * <p>
 * This means that use and onStoppedUsing methods can't be overwritten if extending RangedWeaponItem class.
 */
public interface ICustomArrow extends IAbility {

    /**
     * Called in {@link net.soulsweaponry.mixin.ArrowItemMixin} to replace the normal arrow with a custom
     * projectile instance if the bow has one.
     * @param world world
     * @param bowStack item stack of the bow
     * @param arrowStack item stack of the arrow used, can contain data from tipped arrows
     * @param shooter shooter
     * @return new custom projectile instance, null if no custom one is used
     */
    AbstractArrow getModifiedProjectile(Level world, ItemStack bowStack, ItemStack arrowStack, LivingEntity shooter, AbstractArrow originalArrow);

    @Override
    default ItemUseAnimation getUseAction() {
        return ItemUseAnimation.BOW;
    }

    @Override
    default boolean isChargeToUse() {
        return true;
    }
}
