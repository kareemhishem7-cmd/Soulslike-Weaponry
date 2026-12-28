package net.soulsweaponry.mixin;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractArrow.class)
public interface PersistentProjectileEntityAccessor {

    @Accessor("weapon")
    void setWeaponStack(ItemStack weapon);

    @Accessor("life")
    void setLife(int life);

    @Accessor("life")
    int getLife();
}
