package net.soulsweaponry.networking.S2C.receivers;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.soulsweaponry.networking.S2C.packets.ChainLightningS2C;
import net.soulsweaponry.particles.ChainLightningHandler;

public class ChainLightningS2CReceiver {

    public static void receive(ChainLightningS2C packet, ClientPlayNetworking.Context ctx) {
        Minecraft client = ctx.client();
        if (client.level == null) {
            return;
        }
        client.execute(() -> ChainLightningHandler.spawnChainLightning(client.level, packet.from(), packet.to()));
    }
}
