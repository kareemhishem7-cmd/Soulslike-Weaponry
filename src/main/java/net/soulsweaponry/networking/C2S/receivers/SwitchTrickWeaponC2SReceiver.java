package net.soulsweaponry.networking.C2S.receivers;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.api.trickweapon.TrickWeaponUtil;
import net.soulsweaponry.items.abilities.IConfigDisable;
import net.soulsweaponry.networking.C2S.packets.SwitchTrickWeaponC2S;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.SoundRegistry;

public class SwitchTrickWeaponC2SReceiver {

    public static void receive(SwitchTrickWeaponC2S pkt, ServerPlayNetworking.Context ctx) {
        MinecraftServer server = ctx.server();
        if (server == null) {
            return;
        }
        ServerPlayer player = ctx.player();
        ServerLevel serverWorld = player.serverLevel();
        server.execute(() -> {
            ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
            Item handItem = stack.getItem();
            ItemStack newWeapon = TrickWeaponUtil.getMappedStack(serverWorld, stack);
            if (newWeapon != null && !player.getCooldowns().isOnCooldown(handItem)) {
                if (newWeapon.getItem() instanceof IConfigDisable disable && disable.isDisabled(stack)) {
                    disable.notifyDisabled(player);
                    return;
                }
                player.getCooldowns().addCooldown(newWeapon.getItem(), 20);
                serverWorld.playSound(null, player.blockPosition(), SoundRegistry.TRICK_WEAPON_EVENT, SoundSource.PLAYERS, 0.8f, Mth.nextFloat(player.getRandom(), 0.75f, 1.5f));
                ParticleHandler.particleSphereList(serverWorld, 20, player.getX(), player.getY(), player.getZ(), ParticleEvents.DARK_EXPLOSION_LIST, 0.3f);
                int slot = player.getInventory().selected;
                player.getInventory().removeItemNoUpdate(slot);
                player.getInventory().add(slot, newWeapon);
            }
        });
    }
}
