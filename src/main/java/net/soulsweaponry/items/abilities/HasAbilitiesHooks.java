package net.soulsweaponry.items.abilities;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;
import java.util.OptionalInt;

public final class HasAbilitiesHooks {

    public static boolean postHit(IHasAbilities self, ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!self.isDisabled(stack)) {
            self.getAbilities().forEach(a -> a.postHit(stack, target, attacker));
        }
        return true;
    }

    public static InteractionResultHolder<ItemStack> use(IHasAbilities self, Level world, Player user, InteractionHand hand) {
        if (self.isDisabled(user.getItemInHand(hand))) {
            self.notifyDisabled(user);
            return InteractionResultHolder.fail(user.getItemInHand(hand));
        }

        ItemStack itemStack = user.getItemInHand(hand);

        boolean sneaking = user.isShiftKeyDown();
        boolean offhand = hand == InteractionHand.OFF_HAND;
        boolean hasSneakAbility = self.hasSneakToUseAbility();
        boolean hasOffhandAbility = self.hasOffhandToUseAbility();

        List<IAbility> abilities = self.getAbilities();
        boolean hasSneakCharge = abilities.stream()
                .anyMatch(a -> a.isSneakAbility() && a.isChargeToUse());
        boolean hasOffhandCharge = abilities.stream()
                .anyMatch(a -> a.isOffhandAbility() && a.isChargeToUse());
        boolean hasNormalCharge = abilities.stream()
                .anyMatch(a -> !a.isSneakAbility() && !a.isOffhandAbility() && a.isChargeToUse());

        boolean hasChargeInThisMode;
        if (sneaking && hasSneakAbility) {
            // Sneaking mode:
            //  - If there is a sneaking charge ability, use charge.
            //  - Else, fall back to normal charge.
            hasChargeInThisMode = hasSneakCharge || hasNormalCharge;
        } else if (offhand && hasOffhandAbility) {
            // Offhand mode:
            //  - Prefer offhand charge if present, otherwise fall back to normal charge.
            hasChargeInThisMode = hasOffhandCharge || hasNormalCharge;
        } else {
            // Normal (not sneaking/offhand-prioritized) mode:
            //  - Only normal charge counts. Sneak-only charge shouldn't trigger here.
            hasChargeInThisMode = hasNormalCharge;
        }

        // Charging ability
        if (hasChargeInThisMode) {
            if (ConfigConstructor.prioritize_off_hand_shield_over_weapon && user.getOffhandItem().getItem() instanceof ShieldItem) {
                return InteractionResultHolder.fail(itemStack);
            } else if (itemStack.getDamageValue() >= itemStack.getMaxDamage() - 1) {
                return InteractionResultHolder.fail(itemStack);
            } else if (self.preventUse(itemStack, user)) {
                return InteractionResultHolder.fail(itemStack);
            } else {
                user.startUsingItem(hand);
                return InteractionResultHolder.consume(itemStack);
            }
        }

        // Not charging, just regular use
        ItemStack out = itemStack;

        boolean sawSuccess = false;
        boolean sawConsume = false;
        boolean sawConsumePartial = false;
        boolean sawSuccessNoItemUsed = false;
        boolean sawFail = false;

        for (var a : abilities) {
            InteractionResultHolder<ItemStack> r;
            if (hasSneakAbility && sneaking) {
                r = a.sneakingUse(world, user, hand, out);
            } else if (hasOffhandAbility && offhand) {
                r = a.offhandUse(world, user, hand, out);
            } else {
                r = a.use(world, user, hand, out);
            }
            out = r.getObject();
            switch (r.getResult()) {
                case SUCCESS -> sawSuccess = true;
                case CONSUME -> sawConsume = true;
                case CONSUME_PARTIAL -> sawConsumePartial = true;
                case SUCCESS_NO_ITEM_USED -> sawSuccessNoItemUsed = true;
                case FAIL -> sawFail = true;
                case PASS -> {}
            }
        }

        if (sawSuccess) {
            return InteractionResultHolder.sidedSuccess(out, world.isClientSide());
        }
        if (sawConsume) {
            return InteractionResultHolder.consume(out);
        }
        if (sawSuccessNoItemUsed) {
            return new InteractionResultHolder<>(InteractionResult.SUCCESS_NO_ITEM_USED, out);
        }
        if (sawConsumePartial) {
            return new InteractionResultHolder<>(InteractionResult.CONSUME_PARTIAL, out);
        }
        if (sawFail) {
            return InteractionResultHolder.fail(out);
        }
        return InteractionResultHolder.pass(out);
    }

    public static void onStoppedUsing(IHasAbilities self, ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
        boolean sneaking = user.isShiftKeyDown();
        boolean offhand = user.getOffhandItem().is(stack.getItem());
        int fixedTicks = WeaponUtil.getChargeTime(stack, user, remainingUseTicks);

        // Only look at charge abilities when deciding the mode.
        boolean hasSneakChargeAbility = self.getAbilities().stream()
                .anyMatch(a -> a.isChargeToUse() && a.isSneakAbility());
        boolean hasOffhandChargeAbility = self.getAbilities().stream()
                .anyMatch(a -> a.isChargeToUse() && a.isOffhandAbility());

        for (IAbility a : self.getAbilities()) {
            if (sneaking && hasSneakChargeAbility) {
                // Sneak mode, only sneaking charge abilities fire, everything else is suppressed.
                if (a.isSneakAbility() && a.isChargeToUse()) {
                    a.sneakingOnStoppedUsing(stack, world, user, fixedTicks);
                }
                continue;
            }

            if (offhand && hasOffhandChargeAbility) {
                // Offhand mode, only offhand charge abilities fire.
                if (a.isOffhandAbility() && a.isChargeToUse()) {
                    a.offhandOnStoppedUsing(stack, world, user, fixedTicks);
                }
                continue;
            }

            // Normal mode, only non-sneak, non-offhand abilities handle onStoppedUsing.
            if (!a.isSneakAbility() && !a.isOffhandAbility()) {
                a.onStoppedUsing(stack, world, user, fixedTicks);
            }
        }
    }

    public static float getBonusAttackDamage(IHasAbilities self, Entity target, float baseAttackDamage, DamageSource damageSource) {
        if (self.isDisabled(ItemStack.EMPTY)) {
            return 0f;
        }
        return (float) self.getAbilities().stream().mapToDouble(a -> a.getBonusAttackDamage(target, baseAttackDamage, damageSource)).sum();
    }

    public static ItemUseAnimation getUseAction(IHasAbilities self, ItemStack stack) {
        ItemUseAnimation best = ItemUseAnimation.NONE;
        int bestPrio = Integer.MIN_VALUE;

        for (IAbility a : self.getAbilities()) {
            if (a.isSneakAbility() || a.isOffhandAbility()) {
                continue;
            }
            ItemUseAnimation hint = a.getUseAction();
            int pr = a.useActionPriority();
            if (hint != ItemUseAnimation.NONE && pr > bestPrio) {
                best = hint;
                bestPrio = pr;
            }
        }
        if (best != ItemUseAnimation.NONE) {
            return best;
        }
        return self.hasChargeToUseAbility() ? ItemUseAnimation.SPEAR : ItemUseAnimation.NONE;
    }

    public static int getMaxUseTime(IHasAbilities self, ItemStack stack, LivingEntity user) {
        boolean sneaking = user.isShiftKeyDown();
        boolean offhand = user.getOffhandItem().is(stack.getItem());

        List<IAbility> abilities = self.getAbilities();
        boolean hasSneakCharge = abilities.stream()
                .anyMatch(a -> a.isSneakAbility() && a.isChargeToUse());
        boolean hasOffhandCharge = abilities.stream()
                .anyMatch(a -> a.isOffhandAbility() && a.isChargeToUse());
        boolean hasNormalCharge = abilities.stream()
                .anyMatch(a -> !a.isSneakAbility() && !a.isOffhandAbility() && a.isChargeToUse());

        // Choose which abilities can actually handle the charge in this context
        List<IAbility> subset;
        if (sneaking && hasSneakCharge) {
            subset = abilities.stream()
                    .filter(a -> a.isSneakAbility() && a.isChargeToUse())
                    .toList();
        } else if (offhand && hasOffhandCharge) {
            subset = abilities.stream()
                    .filter(a -> a.isOffhandAbility() && a.isChargeToUse())
                    .toList();
        } else if (hasNormalCharge) {
            subset = abilities.stream()
                    .filter(a -> !a.isSneakAbility() && !a.isOffhandAbility() && a.isChargeToUse())
                    .toList();
        } else {
            // No charge abilities at all, fall back to original behavior for non-charge custom maxUseTime
            subset = abilities.stream()
                    .filter(a -> {
                        if (sneaking && self.hasSneakToUseAbility()) return a.isSneakAbility();
                        if (offhand && self.hasOffhandToUseAbility()) return a.isOffhandAbility();
                        return !a.isSneakAbility() && !a.isOffhandAbility();
                    })
                    .toList();
        }

        // Abilities override max use time if they want to
        OptionalInt maxUse = subset.stream()
                .mapToInt(a -> a.getMaxUseTime(stack, user))
                .filter(v -> v >= 0)
                .max();

        if (maxUse.isPresent()) {
            return maxUse.getAsInt();
        }

        // Default is 72000 if any of the subset are charge abilities, else 0
        boolean hasCharge = subset.stream().anyMatch(IAbility::isChargeToUse);
        return hasCharge ? 72000 : 0;
    }

    public static void inventoryTick(IHasAbilities self, ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        if (entity instanceof Player player && self.preventUse(stack, player)) {
            return;
        }
        if (!self.isDisabled(stack)) {
            self.getAbilities().forEach(a -> a.inventoryTick(stack, world, entity, slot, selected));
        }
    }

    public static InteractionResult useOnEntity(IHasAbilities self, ItemStack stack, Player user, LivingEntity entity, InteractionHand hand) {
        if (self.isDisabled(stack) || self.preventUse(stack, user)) {
            return InteractionResult.FAIL;
        }
        boolean sawSuccess = false;
        boolean sawConsume = false;
        boolean sawConsumePartial = false;
        boolean sawSuccessNoItemUsed = false;
        boolean sawFail = false;

        for (var a : self.getAbilities()) {
            InteractionResult result = a.useOnEntity(stack, user, entity, hand);
            switch (result) {
                case SUCCESS -> sawSuccess = true;
                case CONSUME -> sawConsume = true;
                case CONSUME_PARTIAL -> sawConsumePartial = true;
                case SUCCESS_NO_ITEM_USED -> sawSuccessNoItemUsed = true;
                case FAIL -> sawFail = true;
                case PASS -> {}
            }
        }
        if (sawSuccess) {
            return InteractionResult.SUCCESS;
        }
        if (sawConsume) {
            return InteractionResult.CONSUME;
        }
        if (sawSuccessNoItemUsed) {
            return InteractionResult.SUCCESS_NO_ITEM_USED;
        }
        if (sawConsumePartial) {
            return InteractionResult.CONSUME_PARTIAL;
        }
        if (sawFail) {
            return InteractionResult.FAIL;
        }
        return InteractionResult.PASS;
    }

    public static void usageTick(IHasAbilities self, Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        boolean sneaking = user.isShiftKeyDown();
        boolean offhand = user.getOffhandItem().is(stack.getItem());

        boolean hasSneakChargeAbility = self.getAbilities().stream()
                .anyMatch(a -> a.isChargeToUse() && a.isSneakAbility());
        boolean hasOffhandChargeAbility = self.getAbilities().stream()
                .anyMatch(a -> a.isChargeToUse() && a.isOffhandAbility());

        for (IAbility a : self.getAbilities()) {
            if (sneaking && hasSneakChargeAbility) {
                if (a.isSneakAbility() && a.isChargeToUse()) {
                    a.sneakingUsageTick(world, user, stack, remainingUseTicks);
                }
                continue;
            }
            if (offhand && hasOffhandChargeAbility) {
                if (a.isOffhandAbility() && a.isChargeToUse()) {
                    a.offhandUsageTick(world, user, stack, remainingUseTicks);
                }
                continue;
            }
            if (!a.isSneakAbility() && !a.isOffhandAbility()) {
                a.usageTick(world, user, stack, remainingUseTicks);
            }
        }
    }

    public static ItemStack finishUsing(IHasAbilities self, ItemStack stack, Level world, LivingEntity user) {
        if (self.isDisabled(stack)) {
            return stack;
        }
        self.getAbilities().forEach(a -> a.finishUsing(stack, world, user));
        return stack;
    }
}
