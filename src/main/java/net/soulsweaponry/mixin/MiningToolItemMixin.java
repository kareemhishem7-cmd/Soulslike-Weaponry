package net.soulsweaponry.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.HasAbilitiesHooks;
import net.soulsweaponry.items.abilities.IHasAbilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DiggerItem.class)
public abstract class MiningToolItemMixin implements IHasAbilities {

    @Inject(method = "postHit", at = @At("RETURN"), cancellable = true)
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker, CallbackInfoReturnable<Boolean> info) {
        if (this.getAbilities().isEmpty()) {
            return;
        }
        boolean vanilla = info.getReturnValue();
        boolean abilities = HasAbilitiesHooks.postHit(this, stack, target, attacker);
        info.setReturnValue(vanilla || abilities);
    }
}
