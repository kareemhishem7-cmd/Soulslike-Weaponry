package net.soulsweaponry.networking.S2C.receivers;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.networking.S2C.packets.ParticleOutburstS2C;
import net.soulsweaponry.particles.ParticleHandler;

import java.util.List;

public class ParticleOutburstS2CReceiver {

    public static void receive(ParticleOutburstS2C pkt, ClientPlayNetworking.Context ctx) {
        Minecraft client = ctx.client();
        if (client.level == null) {
            return;
        }
        client.execute(() -> {
            ClientLevel world = client.level;
            List<Vec3> list = ParticleHandler.getParticleOutburstCords(pkt.amount(), new Vec3(pkt.dividerX(), pkt.dividerY(), pkt.dividerZ()), pkt.sizeMod());
            for (Vec3 vec : list) {
                world.addParticle(pkt.effect(), pkt.x(), pkt.y(), pkt.z(), vec.x, vec.y, vec.z);
            }
        });
    }
}
