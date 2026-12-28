package net.soulsweaponry.compat;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class PrometheusCompat {

    public static int getSoulFireAspect(ItemStack stack, RegistryAccess registryAccess) {
        return 0;
    }

    public static void igniteNormalFire(LivingEntity target, float seconds) {
        target.igniteForSeconds(seconds);
    }

    public static void igniteSoulFire(LivingEntity target, float seconds) {
        target.igniteForSeconds(seconds);
    }
}
