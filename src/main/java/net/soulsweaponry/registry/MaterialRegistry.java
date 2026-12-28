package net.soulsweaponry.registry;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.util.ModTags;

import java.util.EnumMap;

public class MaterialRegistry {

    public static final ArmorMaterial CHAOS_ARMOR = new ArmorMaterial(
            55, createMapWithArray(ConfigConstructor.chaos_armor_armor_points),
            15, SoundEvents.ARMOR_EQUIP_NETHERITE, 4.0f, 0.2f,
            ModTags.Items.CHAOS_ARMOR_REPAIR, assetKey("chaos_armor"));

    public static final ArmorMaterial ENHANCED_CHAOS_ARMOR = new ArmorMaterial(
            70, createMapWithArray(ConfigConstructor.enhanced_chaos_armor_armor_points),
            15, SoundEvents.ARMOR_EQUIP_NETHERITE, 4.0f, 0.2f,
            ModTags.Items.CHAOS_ARMOR_REPAIR, assetKey("enhanced_chaos_armor"));

    public static final ArmorMaterial WITHERED_ARMOR = new ArmorMaterial(
            55, createMapWithArray(ConfigConstructor.withered_armor_armor_points),
            15, SoundEvents.ARMOR_EQUIP_NETHERITE, 4.0f, 0.2f,
            ModTags.Items.WITHERED_ARMOR_REPAIR, assetKey("withered_armor"));

    public static final ArmorMaterial ENHANCED_WITHERED_ARMOR = new ArmorMaterial(
            70, createMapWithArray(ConfigConstructor.enhanced_withered_armor_armor_points),
            15, SoundEvents.ARMOR_EQUIP_NETHERITE, 4.0f, 0.2f,
            ModTags.Items.WITHERED_ARMOR_REPAIR, assetKey("enhanced_withered_armor"));

    public static final ArmorMaterial CHAOS_SET = new ArmorMaterial(
            37, createMapWithArray(ConfigConstructor.chaos_set_armor_points),
            10, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0f, 0.0f,
            ModTags.Items.MOONSTONE_REPAIR, assetKey("chaos_set"));

    public static final ArmorMaterial SOUL_INGOT = new ArmorMaterial(
            34, createMapWithArray(ConfigConstructor.soul_ingot_armor_points),
            10, SoundEvents.ARMOR_EQUIP_IRON, 0.0f, 0.0f,
            ModTags.Items.SOUL_INGOT_REPAIR, assetKey("soul_ingot"));

    public static final ArmorMaterial SOUL_ROBES = new ArmorMaterial(
            16, createMapWithArray(ConfigConstructor.soul_robes_armor_points),
            30, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0f, 0.0f,
            ModTags.Items.SOUL_INGOT_REPAIR, assetKey("soul_robes"));

    public static final ArmorMaterial FORLORN_ARMOR = new ArmorMaterial(
            30, createMapWithArray(ConfigConstructor.forlorn_armor_armor_points),
            8, SoundEvents.ARMOR_EQUIP_IRON, 0.0f, 0.0f,
            ModTags.Items.SOUL_INGOT_REPAIR, assetKey("forlorn"));

    private static ResourceKey<EquipmentAsset> assetKey(String name) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, name));
    }

    private static EnumMap<ArmorType, Integer> createMapWithArray(float[] array) {
        if (array.length != 4) {
            throw new IllegalArgumentException("Armor points array needs to have 4 elements!");
        }
        return Util.make(new EnumMap<>(ArmorType.class), map -> {
            map.put(ArmorType.BOOTS, (int) array[0]);
            map.put(ArmorType.LEGGINGS, (int) array[1]);
            map.put(ArmorType.CHESTPLATE, (int) array[2]);
            map.put(ArmorType.HELMET, (int) array[3]);
            map.put(ArmorType.BODY, (int) array[2]);
        });
    }
}
