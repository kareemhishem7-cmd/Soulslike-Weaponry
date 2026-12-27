package net.soulsweaponry.networking.S2C.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

/**
 * Packet for determining the effects upon exiting Umbral Trespass ability used in {@link net.soulsweaponry.items.abilities.use.UmbralTrespass}.
 */
public record UTDamageCooldownSyncS2C(float damage, int cooldown, float heal, double maxHealthBonus) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "umbral_trespass_damage_cooldown_sync");
    public static final Type<UTDamageCooldownSyncS2C> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, UTDamageCooldownSyncS2C> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.FLOAT, UTDamageCooldownSyncS2C::damage,
                    ByteBufCodecs.INT, UTDamageCooldownSyncS2C::cooldown,
                    ByteBufCodecs.FLOAT, UTDamageCooldownSyncS2C::heal,
                    ByteBufCodecs.DOUBLE, UTDamageCooldownSyncS2C::maxHealthBonus,
                    UTDamageCooldownSyncS2C::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}