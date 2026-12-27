package net.soulsweaponry.networking.S2C.packets;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

public record SingleParticleS2C(ParticleOptions effect, double x, double y, double z,
                                 double velX, double velY, double velZ) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "single_particle");
    public static final CustomPacketPayload.Type<SingleParticleS2C> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, SingleParticleS2C> CODEC =
            StreamCodec.ofMember(
                    (pkt, buf) -> {
                        ByteBufCodecs.fromCodecWithRegistries(ParticleTypes.CODEC)
                                .encode(buf, pkt.effect());
                        buf.writeDouble(pkt.x());
                        buf.writeDouble(pkt.y());
                        buf.writeDouble(pkt.z());
                        buf.writeDouble(pkt.velX());
                        buf.writeDouble(pkt.velY());
                        buf.writeDouble(pkt.velZ());
                    },
                    buf -> {
                        ParticleOptions effect = ByteBufCodecs
                                .fromCodecWithRegistries(ParticleTypes.CODEC)
                                .decode(buf);
                        double x = buf.readDouble();
                        double y = buf.readDouble();
                        double z = buf.readDouble();
                        double velX = buf.readDouble();
                        double velY = buf.readDouble();
                        double velZ = buf.readDouble();
                        return new SingleParticleS2C(effect, x, y, z, velX, velY, velZ);
                    }
            );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}