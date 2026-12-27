package net.soulsweaponry.networking.S2C.packets;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

public record ParticleSphereS2C(ParticleOptions effect, double x, double y, double z,
                               int amount, float sizeMod) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "sphere_particles");
    public static final CustomPacketPayload.Type<ParticleSphereS2C> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ParticleSphereS2C> CODEC =
            StreamCodec.ofMember(
                    (pkt, buf) -> {
                        ByteBufCodecs.fromCodecWithRegistries(ParticleTypes.CODEC)
                                .encode(buf, pkt.effect());
                        buf.writeDouble(pkt.x());
                        buf.writeDouble(pkt.y());
                        buf.writeDouble(pkt.z());
                        buf.writeInt(pkt.amount());
                        buf.writeFloat(pkt.sizeMod());
                    },
                    buf -> {
                        ParticleOptions effect = ByteBufCodecs
                                .fromCodecWithRegistries(ParticleTypes.CODEC)
                                .decode(buf);
                        double x = buf.readDouble();
                        double y = buf.readDouble();
                        double z = buf.readDouble();
                        int amount = buf.readInt();
                        float sizeMod = buf.readFloat();
                        return new ParticleSphereS2C(effect, x, y, z, amount, sizeMod);
                    }
            );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}