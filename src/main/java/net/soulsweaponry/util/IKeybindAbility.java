package net.soulsweaponry.util;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Deprecated
public interface IKeybindAbility {
    //TODO slowly remove this from every item since it has been merged with IAbility

    /**
     * Server side effects.
     * The check for whether the item is {@code IConfigDisable.isDisabled()} is true or not is checked before this method is called.
     * Notification if it is disabled is sent to the player from the client side.
     * @param world server world
     * @param stack item stack
     * @param player (server) player
     */
    void useKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player);

    /**
     * Client side effects.
     * The check for whether the item is {@code IConfigDisable.isDisabled()} is true or not is checked before this method is called.
     * Notification if it is disabled is sent to the player from the client side.
     * @param world client world
     * @param stack item stack
     * @param player client player
     */
    void useKeybindAbilityClient(ClientLevel world, ItemStack stack, Player player);
}
