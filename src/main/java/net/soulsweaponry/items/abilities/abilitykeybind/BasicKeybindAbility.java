package net.soulsweaponry.items.abilities.abilitykeybind;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.util.WeaponUtil;
import org.apache.logging.log4j.util.TriConsumer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Template for a simple keybind ability such as just adding an effect (server side) and playing a sound effect (client side).
 * Will not trigger if the player has {@link net.soulsweaponry.registry.EffectRegistry#COOLDOWN} effect.
 * @param serverEffects server side effects, such as spawning entities
 * @param clientEffects client side effects, such as particles or sounds, the world is of a client world
 * @param tooltips tooltips of the ability
 * @param stackDamage
 * @param minCooldown
 * @param cooldown
 * @param reducedCooldownPerLvl
 */
public record BasicKeybindAbility(
        TriConsumer<ServerLevel, ItemStack, Player> serverEffects,
        TriConsumer<Level, ItemStack, Player> clientEffects,
        List<Component> tooltips, int stackDamage, int minCooldown, int cooldown, int reducedCooldownPerLvl
) implements IKeybindAbility {

    @Override
    public void useKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        if (this.hasCooldownEffect(player)) {
            this.notifyCooldown(player);
            return;
        }
        this.serverEffects.accept(world, stack, player);
        if (!player.isCreative()) {
            stack.hurtAndBreak(this.stackDamage, player, WeaponUtil.getActiveHandSlot(player));
            this.applyEffectCooldown(player, Math.max(this.minCooldown, this.cooldown - WeaponUtil.getUpgradeLevel(stack) * this.reducedCooldownPerLvl));
        }
    }

    @Override
    public void useKeybindAbilityClient(ClientLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        if (this.hasCooldownEffect(player)) {
            return;
        }
        this.clientEffects.accept(world, stack, player);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return this.tooltips;
    }
}
