package net.soulsweaponry.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.soulsweaponry.SoulsWeaponry;

@SuppressWarnings("unused")
public class ModTags {

    public static class Blocks {

        public static final TagKey<Block> NEEDS_IRON_BLOCK_TOOL = createTag("needs_iron_block_tool");
        public static final TagKey<Block> INCORRECT_FOR_IRON_BLOCK_TOOL = createTag("incorrect_for_iron_block_tool");

        public static final TagKey<Block> NEEDS_LOST_SOUL_TOOL = createTag("needs_lost_soul_tool");
        public static final TagKey<Block> INCORRECT_FOR_LOST_SOUL_TOOL = createTag("incorrect_for_lost_soul_tool");

        public static final TagKey<Block> NEEDS_LOST_SOUL_DURABLE_TOOL = createTag("needs_lost_soul_durable_tool");
        public static final TagKey<Block> INCORRECT_FOR_LOST_SOUL_DURABLE_TOOL = createTag("incorrect_for_lost_soul_durable_tool");

        public static final TagKey<Block> NEEDS_MOONSTONE_OR_VERGLAS_TOOL = createTag("needs_moonstone_or_verglas_tool");
        public static final TagKey<Block> INCORRECT_FOR_MOONSTONE_OR_VERGLAS_TOOL = createTag("incorrect_for_moonstone_or_verglas_tool");

        public static final TagKey<Block> NEEDS_CRIMSON_INGOT_TOOL = createTag("needs_crimson_ingot_tool");
        public static final TagKey<Block> INCORRECT_CRIMSON_INGOT_TOOL = createTag("incorrect_crimson_ingot_tool");

        public static final TagKey<Block> NEEDS_MOONSTONE_TOOL = createTag("needs_moonstone_tool");
        public static final TagKey<Block> INCORRECT_FOR_MOONSTONE_TOOL = createTag("incorrect_for_moonstone_tool");

        public static final TagKey<Block> NEEDS_ECHO_SHARD_TOOL = createTag("needs_echo_shard_tool");
        public static final TagKey<Block> INCORRECT_FOR_ECHO_SHARD_TOOL = createTag("incorrect_for_echo_shard_tool");

        private static TagKey<Block> createTag(String name) {
            return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, name));
        }

        private static TagKey<Block> createCommonTag(String name) {
            return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", name));
        }
    }

    public static class Items {

        public static final TagKey<Item> LORD_SOUL = createTag("lord_soul");
        public static final TagKey<Item> UPGRADABLE_MOONLIGHT_SWORDS = createTag("upgradable_moonlight_swords");
        public static final TagKey<Item> DUO_BOSS_SOULS = createTag("duo_boss_souls");
        public static final TagKey<Item> TRICK_WEAPONS = createTag("trick_weapons");
        public static final TagKey<Item> GUNS = createTag("guns");
        public static final TagKey<Item> LOST_SOUL_REPAIR = createTag("lost_soul_items_repair_ingredients");
        public static final TagKey<Item> IRON_BLOCK_REPAIR = createTag("iron_block_repair_ingredients");
        public static final TagKey<Item> MOONSTONE_OR_VERGLAS_REPAIR = createTag("moonstone_or_verglas_repair_ingredients");
        public static final TagKey<Item> CRIMSON_INGOT_REPAIR = createTag("crimson_ingot_repair_ingredients");
        public static final TagKey<Item> ECHO_SHARD_REPAIR = createTag("echo_shard_repair_ingredients");
        public static final TagKey<Item> CHAOS_ARMOR_REPAIR = createTag("chaos_armor_repair_ingredients");
        public static final TagKey<Item> WITHERED_ARMOR_REPAIR = createTag("withered_armor_repair_ingredients");
        public static final TagKey<Item> MOONSTONE_REPAIR = createTag("moonstone_repair_ingredients");
        public static final TagKey<Item> SOUL_INGOT_REPAIR = createTag("soul_ingot_repair_ingredients");
        public static final TagKey<Item> DRAGONBANE_MATERIAL = createTag("dragonbane_material");
        public static final TagKey<Item> GUN_ENCHANTABLE = createTag("enchantable/gun");
        public static final TagKey<Item> HEAVY_WEAPONS = createTag("heavy_weapons");
        public static final TagKey<Item> SCYTHES = createTag("scythes");
        public static final TagKey<Item> SUMMONABLE_WEAPONS = createTag("summonable_weapons");
        public static final TagKey<Item> STAVES = createTag("staves");
        public static final TagKey<Item> SOUL_HARVESTING_WEAPONS = createTag("soul_harvesting_weapons");
        public static final TagKey<Item> MELEE_ITEM_UPGRADABLES = createTag("melee_item_upgradables");
        public static final TagKey<Item> RANGED_ITEM_UPGRADABLES = createTag("ranged_item_upgradables");

        public static final TagKey<Item> DEMON_HEARTS = createCommonTag("demon_hearts");
        public static final TagKey<Item> SILVER_INGOTS = createCommonTag("silver_ingots");
        public static final TagKey<Item> LOST_SOUL = createCommonTag("lost_soul");

        private static TagKey<Item> createTag(String name) {
            return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, name));
        }

        private static TagKey<Item> createCommonTag(String name) {
            return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", name));
        }
    }

    public static class Structures {
        public static final TagKey<Structure> DECAYING_KINGDOM = createTag("decaying_kingdom");
        public static final TagKey<Structure> CHAMPIONS_GRAVES = createTag("champions_graves");

        private static TagKey<Structure> createTag(String id) {
            return TagKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, id));
        }
    }

    public static class Entities {
        public static final TagKey<EntityType<?>> SKELETONS = createCommonTag("skeletons");
        public static final TagKey<EntityType<?>> RANGED_MOBS = createCommonTag("ranged_mobs");
        public static final TagKey<EntityType<?>> DRAGONS = createCommonTag("dragons");

        private static TagKey<EntityType<?>> createCommonTag(String id) {
            return TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("c", id));
        }
    }

    public static class Effects {
        public static final TagKey<MobEffect> DAMAGE_OVER_TIME = createCommonTag("damage_over_time");
        public static final TagKey<MobEffect> NIGHTLORD_ATTACK_BOOST_GAINED_FROM = createTag("nightlord_attack_boost_gained_from");

        private static TagKey<MobEffect> createCommonTag(String id) {
            return TagKey.create(Registries.MOB_EFFECT, Identifier.fromNamespaceAndPath("c", id));
        }

        private static TagKey<MobEffect> createTag(String id) {
            return TagKey.create(Registries.MOB_EFFECT, Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, id));
        }
    }

    public static class Enchantments {
        public static final TagKey<Enchantment> BULLET_COLLISION_EXCLUSIVE_SET = createTag("exclusive_set/bullet_collision");
        public static final TagKey<Enchantment> APPLY_FIRE = createTag("apply_fire");
        public static final TagKey<Enchantment> PREVENTS_AMMO_CONSUME = createTag("prevents_ammo_consume");

        private static TagKey<Enchantment> createTag(String id) {
            return TagKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, id));
        }
    }
}
