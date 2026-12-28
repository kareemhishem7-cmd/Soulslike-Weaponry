package net.soulsweaponry.mixin;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractArrow.class)
public interface PersistentProjectileEntityInvoker {

    @Invoker("setPierceLevel")
    void invokeSetPierceLevel(byte level);
}
