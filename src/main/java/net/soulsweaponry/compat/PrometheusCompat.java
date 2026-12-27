package net.soulsweaponry.compat;

import it.crystalnest.prometheus.api.FireManager;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public class PrometheusCompat {

    private static final ResourceLocation SOUL_FIRE_ASPECT_ID = ResourceLocation.parse("soul_fire_aspect");

    public static int getSoulFireAspect(ItemStack stack, RegistryAccess registryManager) {
        Registry<Enchantment> enchantmentRegistry = registryManager.registryOrThrow(Registries.ENCHANTMENT);
        Optional<Holder.Reference<Enchantment>> op = enchantmentRegistry.getHolder(SOUL_FIRE_ASPECT_ID);
        if (op.isPresent()) {
            Holder<Enchantment> soulFireAspect = op.get();
            return EnchantmentHelper.getItemEnchantmentLevel(soulFireAspect, stack);
        }
        return 0;
    }

    public static void igniteNormalFire(LivingEntity target, float seconds) {
        FireManager.setOnFire(target, seconds, FireManager.DEFAULT_FIRE_TYPE);
    }

    public static void igniteSoulFire(LivingEntity target, float seconds) {
        FireManager.setOnFire(target, seconds, FireManager.SOUL_FIRE_TYPE);
    }
}
