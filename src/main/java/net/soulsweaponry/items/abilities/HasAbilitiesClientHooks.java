package net.soulsweaponry.items.abilities;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class HasAbilitiesClientHooks {

    public static void useKeybindAbilityClient(IHasAbilities self, ClientLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        if (self.isDisabled(stack)) {
            self.notifyDisabled(player);
            return;
        }

        boolean sneaking = player.isShiftKeyDown();
        boolean offhand = player.getOffhandItem().is(stack.getItem());

        List<IAbility> abilities = self.getAbilities();

        // Only look at abilities that actually care about the keybind
        boolean hasSneakKeybindAbility = abilities.stream()
                .anyMatch(a -> a.isKeybindAbility() && a.isSneakAbility());
        boolean hasOffhandKeybindAbility = abilities.stream()
                .anyMatch(a -> a.isKeybindAbility() && a.isOffhandAbility());

        for (IAbility a : abilities) {
            if (!a.isKeybindAbility()) {
                continue; // this ability doesn't care about the keybind at all
            }

            if (sneaking && hasSneakKeybindAbility) {
                // Sneaking override mode, only sneaking keybind abilities fire
                if (a.isSneakAbility()) {
                    a.sneakingUseKeybindAbilityClient(world, stack, player, hand);
                }
                continue;
            }

            if (offhand && hasOffhandKeybindAbility) {
                // Offhand override mode, only offhand keybind abilities fire
                if (a.isOffhandAbility()) {
                    a.offhandUseKeybindAbilityClient(world, stack, player, hand);
                }
                continue;
            }

            // No sneaking/offhand keybind override in effect, let abilities behave as they are flagged
            if (sneaking && a.isSneakAbility()) {
                a.sneakingUseKeybindAbilityClient(world, stack, player, hand);
            } else if (offhand && a.isOffhandAbility()) {
                a.offhandUseKeybindAbilityClient(world, stack, player, hand);
            } else if (!a.isSneakAbility() && !a.isOffhandAbility()) {
                a.useKeybindAbilityClient(world, stack, player, hand);
            }
        }
    }

    public static void onAttackClickClient(IHasAbilities self, ClientLevel world, ItemStack stack, Player player) {
        if (self.isDisabled(stack)) {
            return;
        }
        // Can add sneaking versions of this later
        self.getAbilities().forEach(a -> a.onAttackClickClient(world, stack, player));
    }
}
