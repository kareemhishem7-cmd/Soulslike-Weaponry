package net.soulsweaponry.networking.S2C.packets;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

public record ParticleOutburstS2C(ParticleOptions effect, double x, double y, double z, int amount,
                                  double dividerX, double dividerY, double dividerZ, float sizeMod) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "outburst_particles");
    public static final CustomPacketPayload.Type<ParticleOutburstS2C> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ParticleOutburstS2C> CODEC =
            StreamCodec.ofMember(
                    (pkt, buf) -> {
                        ByteBufCodecs.fromCodecWithRegistries(ParticleTypes.CODEC)
                                .encode(buf, pkt.effect());
                        buf.writeDouble(pkt.x());
                        buf.writeDouble(pkt.y());
                        buf.writeDouble(pkt.z());
                        buf.writeInt(pkt.amount());
                        buf.writeDouble(pkt.dividerX());
                        buf.writeDouble(pkt.dividerY());
                        buf.writeDouble(pkt.dividerZ());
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
                        double dividerX = buf.readDouble();
                        double dividerY = buf.readDouble();
                        double dividerZ = buf.readDouble();
                        float sizeMod = buf.readFloat();
                        return new ParticleOutburstS2C(effect, x, y, z, amount, dividerX, dividerY, dividerZ, sizeMod);
                    }
            );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}