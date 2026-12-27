package net.soulsweaponry.registry;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;

import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;

public class ComponentRegistry {

    public static final DataComponentType<Integer> ITEM_UPGRADE_LEVEL = register("item_upgrade_level", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT));
    public static final DataComponentType<Boolean> STORMVEIL_SURGE_EMPOWERED = register("stormveil_surge_empowered", builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final DataComponentType<Integer> SOULS_HARVESTED = register("souls_harvested", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT));
    public static final DataComponentType<Integer> RED_SOULS = register("red_souls", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT));
    public static final DataComponentType<Integer> BLUE_SOULS = register("blue_souls", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT));
    public static final DataComponentType<List<UUID>> SAVED_ENTITY_UUID_LIST = register("saved_entity_uuid_list", b ->
            b.persistent(Codec.list(UUIDUtil.AUTHLIB_CODEC))
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(Codec.list(UUIDUtil.AUTHLIB_CODEC))));
    public static final DataComponentType<Integer> BLADE_DANCE_POST_HIT_COUNTER = register("blade_dance_post_hit_counter", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT));
    public static final DataComponentType<Integer> WITHER_SOUL_RELEASE_COUNTER = register("wither_soul_release_counter", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT));
    public static final DataComponentType<Integer> SHARPENED_STRIKES = register("sharpened_strikes", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT));
    public static final DataComponentType<Integer> ESSENCE = register("essence", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT));
    public static final DataComponentType<Boolean> LUMINATE = register("luminate", builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final DataComponentType<Boolean> IS_CORRUPT_ACTIVE = register("is_corrupt_active", builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final DataComponentType<Float> GUN_BONUS_DAMAGE = register("gun_bonus_damage", builder -> builder.persistent(Codec.FLOAT).networkSynchronized(ByteBufCodecs.FLOAT));
    public static final DataComponentType<Integer> POST_HIT_EFFECT_ID = register("post_hit_effect_id", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT));
    public static final DataComponentType<Integer> KRAKEN_SLAYER_SHOTS_COUNTER = register("kraken_slayer_shots_counter", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT));
    public static final DataComponentType<UUID> SAVED_UUID = register("saved_uuid", b -> b.persistent(UUIDUtil.AUTHLIB_CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));
    public static final DataComponentType<BlockPos> SAVED_BLOCK_POS = register("saved_block_pos", builder -> builder.persistent(BlockPos.CODEC).networkSynchronized(BlockPos.STREAM_CODEC));
    public static final DataComponentType<Boolean> INVISIBLE = register("invisible", builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final DataComponentType<String> MAPPED_TRICK_WEAPON = register("mapped_trick_weapon", builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    public static <T> DataComponentType<T> register(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, name),
                builder.apply(DataComponentType.builder()).build());
    }

    public static void init() {}
}
