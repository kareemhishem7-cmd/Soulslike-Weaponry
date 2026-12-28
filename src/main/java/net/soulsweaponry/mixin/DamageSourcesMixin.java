package net.soulsweaponry.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.soulsweaponry.entity.projectile.arrow.MoonlightArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DamageSources.class)
public class DamageSourcesMixin {

    @Inject(method = "arrow", at = @At("HEAD"), cancellable = true)
    public void interceptArrowDamageSource(AbstractArrow source, Entity attacker, CallbackInfoReturnable<DamageSource> info) {
        if (source instanceof MoonlightArrow) {
            DamageSources sources = (DamageSources)(Object)this;
            info.setReturnValue(sources.indirectMagic(source, attacker));
        }
    }
}
