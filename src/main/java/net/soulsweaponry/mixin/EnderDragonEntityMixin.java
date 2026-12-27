package net.soulsweaponry.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.soulsweaponry.registry.ItemRegistry;

@Mixin(EnderDragon.class)
public class EnderDragonEntityMixin {

    @Unique
    boolean canDropSoul = true;
    
    @Inject(at = @At("TAIL"), method = "updatePostDeath()V")
    protected void updatePostDeath(CallbackInfo info) {
        if (canDropSoul) {
            ItemEntity soul = ((EnderDragon)(Object)this).spawnAtLocation(ItemRegistry.LORD_SOUL_PURPLE);
            if (soul != null) {
                soul.setExtendedLifetime();
                canDropSoul = false;
            }
        }
    }
}
