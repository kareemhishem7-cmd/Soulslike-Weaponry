package net.soulsweaponry.items.abilities;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.registry.ComponentRegistry;

import java.util.Optional;

public interface ISharpened extends IAbility {

    static boolean isEmpowered(ItemStack stack) {
        return getEmpoweredAttacks(stack) > 0;
    }

    static Integer getEmpoweredAttacks(ItemStack stack) {
        return Optional.ofNullable(stack.get(ComponentRegistry.SHARPENED_STRIKES)).orElse(0);
    }

    default void reduceEmpowered(ItemStack stack, Level world, LivingEntity attacker) {
        if (isEmpowered(stack)) {
            stack.set(ComponentRegistry.SHARPENED_STRIKES, getEmpoweredAttacks(stack) - 1);
            if (getEmpoweredAttacks(stack) <= 0) {
                world.playSound(null, attacker.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.PLAYERS, .75f, 1f);
            }
        }
    }

    int getMaxEmpoweredStrikes(ItemStack stack);
}
