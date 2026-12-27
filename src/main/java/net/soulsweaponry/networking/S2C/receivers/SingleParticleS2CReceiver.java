package net.soulsweaponry.networking.S2C.receivers;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.soulsweaponry.networking.S2C.packets.SingleParticleS2C;

public class SingleParticleS2CReceiver {

    public static void receive(SingleParticleS2C pkt, ClientPlayNetworking.Context ctx) {
        Minecraft client = ctx.client();
        if (client.level == null) {
            return;
        }
        client.execute(() -> {
            ClientLevel world = client.level;
            world.addParticle(pkt.effect(), pkt.x(), pkt.y(), pkt.z(), pkt.velX(), pkt.velY(), pkt.velZ());
        });
    }
}
