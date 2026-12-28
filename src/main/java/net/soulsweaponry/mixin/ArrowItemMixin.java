package net.soulsweaponry.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.items.abilities.customarrows.ICustomArrow;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(ArrowItem.class)
public class ArrowItemMixin {

    @Inject(method = "createArrow", at = @At("TAIL"), cancellable = true)
    public void interceptCreateArrow(Level world, ItemStack arrowStack, LivingEntity shooter, @Nullable ItemStack shotFrom, CallbackInfoReturnable<AbstractArrow> info) {
        ItemStack bowStack = shooter.getItemInHand(shooter.getUsedItemHand());
        if (bowStack.getItem() instanceof IHasAbilities bow) {
            Optional<ICustomArrow> op = bow.findAbility(ICustomArrow.class);
            if (op.isPresent()) {
                AbstractArrow projectile = op.get().getModifiedProjectile(world, bowStack, arrowStack, shooter, info.getReturnValue());
                if (projectile != null) {
                    info.setReturnValue(projectile);
                    info.cancel();
                }
            }
        }
    }
}
