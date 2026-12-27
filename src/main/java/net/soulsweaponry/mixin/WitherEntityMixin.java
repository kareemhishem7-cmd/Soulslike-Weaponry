package net.soulsweaponry.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.soulsweaponry.registry.ItemRegistry;

@Mixin(WitherBoss.class)
public class WitherEntityMixin {
    
    @Inject(at = @At("TAIL"), method = "dropEquipment")
    protected void dropEquipment(ServerLevel world, DamageSource source, boolean causedByPlayer, CallbackInfo ci) {
        WitherBoss wither = ((WitherBoss)(Object)this);
        ItemEntity[] drops = {wither.spawnAtLocation(ItemRegistry.LORD_SOUL_VOID), wither.spawnAtLocation(ItemRegistry.SHARD_OF_UNCERTAINTY)};
        for (ItemEntity entity : drops) {
            if (entity != null) {
                entity.setExtendedLifetime();
            }
        }
    }
}
