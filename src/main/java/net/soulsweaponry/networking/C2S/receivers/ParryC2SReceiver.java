package net.soulsweaponry.networking.C2S.receivers;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.items.abilities.otherkeybind.Parry;
import net.soulsweaponry.networking.C2S.packets.ParryC2S;

import java.util.Optional;

public class ParryC2SReceiver {

    public static void receive(ParryC2S pkt, ServerPlayNetworking.Context ctx) {
        MinecraftServer server = ctx.server();
        if (server == null) {
            return;
        }
        ServerPlayer player = ctx.player();
        server.execute(() -> {
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack stack = player.getItemInHand(hand);
                if (stack.getItem() instanceof IHasAbilities hasAbilities) {
                    Optional<Parry> op = hasAbilities.findAbility(Parry.class);
                    if (op.isPresent()) {
                        op.get().parry(player, stack);
                        break;
                    }
                }
            }
        });
    }
}
