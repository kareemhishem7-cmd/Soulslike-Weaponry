package net.soulsweaponry.items.abilities.usagetick;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.stoppedusing.IChargeToUse;
import net.soulsweaponry.util.WeaponUtil;

public interface IChargeUsageTicks extends IChargeToUse {

    @Override
    void usageTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks);

    default void stop(LivingEntity user, ItemStack stack, int ticksUsed) {
        if (user instanceof Player player) {
            this.applyItemCooldown(stack.getItem(), player, this.getCooldown(stack, ticksUsed));
            stack.hurtAndBreak(3, user, WeaponUtil.getActiveHandSlot(player));
        }
    }

    @Override
    default ItemStack finishUsing(ItemStack stack, Level world, LivingEntity user) {
        this.stop(user, stack, 0);
        return stack;
    }

    @Override
    default void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
        this.stop(user, stack, WeaponUtil.getChargeTime(stack, user, remainingUseTicks));
    }

    int getCooldown(ItemStack stack, int ticksUsed);

    @Override
    int getMaxUseTime(ItemStack stack, LivingEntity user);

    @Override
    default int useActionPriority() {
        return 100;
    }

    @Override
    ItemUseAnimation getUseAction();
}
