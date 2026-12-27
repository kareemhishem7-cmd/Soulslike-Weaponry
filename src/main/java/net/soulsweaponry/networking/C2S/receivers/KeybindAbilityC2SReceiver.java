package net.soulsweaponry.networking.C2S.receivers;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.networking.C2S.packets.KeybindAbilityC2S;

public class KeybindAbilityC2SReceiver {

    public static void receive(KeybindAbilityC2S pkt, ServerPlayNetworking.Context ctx) {
        MinecraftServer server = ctx.server();
        if (server == null) {
            return;
        }
        ServerPlayer player = ctx.player();
        ServerLevel serverWorld = player.serverLevel();
        server.execute(() -> {
            for (ItemStack armorStack : player.getArmorSlots()) {
                if (armorStack.getItem() instanceof IHasAbilities abilityItem) {
                    abilityItem.useKeybindAbilityServer(serverWorld, armorStack, player, null);
                }
            }
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack stack = player.getItemInHand(hand);
                if (stack.getItem() instanceof IHasAbilities abilityItem) {
                    abilityItem.useKeybindAbilityServer(serverWorld, stack, player, hand);
                }
            }
        });
    }
}
