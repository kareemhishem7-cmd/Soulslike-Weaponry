package net.soulsweaponry.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.registry.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentTarget;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.enchantments.*;
import net.soulsweaponry.util.ModTags;

import java.util.HashMap;
import java.util.Map;

public class EnchantRegistry {

    public static final Map<ResourceKey<Enchantment>, Boolean> DISABLED_ENCHANTMENTS = new HashMap<>();

    public static final MapCodec<? extends EnchantmentEntityEffect> STAGGER_EFFECT_TYPE = registerEntityEffect("stagger", StaggerEnchantmentEffect.CODEC);

    public static final ResourceKey<Enchantment> FAST_HANDS = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "fast_hands"));
    public static final ResourceKey<Enchantment> STAGGER = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "stagger"));
    public static final ResourceKey<Enchantment> VISCERAL = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "visceral"));
    public static final ResourceKey<Enchantment> TETHER = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "tether"));
    public static final ResourceKey<Enchantment> RICOCHET = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "ricochet"));
    public static final ResourceKey<Enchantment> PHANTOM_TRACE = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "phantom_trace"));
    public static final ResourceKey<Enchantment> FROSTSILVER = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "frostsilver"));
    public static final ResourceKey<Enchantment> BLIGHT_CARRIER = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "blight_carrier"));
    public static final ResourceKey<Enchantment> MISFIRE_CURSE = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "misfire_curse"));
    public static final ResourceKey<Enchantment> CHAIN_LIGHTNING = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "chain_lightning"));
    public static final ResourceKey<Enchantment> EXPLOSIVE_ROUNDS = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "explosive_rounds"));
    public static final ResourceKey<Enchantment> ETHEREAL = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "ethereal"));

    public static void bootstrap(BootstrapContext<Enchantment> registerable) {
        HolderGetter<Enchantment> enchantments = registerable.lookup(Registries.ENCHANTMENT);
        HolderGetter<Item> itemLookup = registerable.lookup(Registries.ITEM);
        registerable.register(FAST_HANDS, Enchantment.enchantment(
                        Enchantment.definition(
                                itemLookup.getOrThrow(ModTags.Items.GUN_ENCHANTABLE),
                                2,
                                3,
                                Enchantment.dynamicCost(10, 10),
                                Enchantment.dynamicCost(15, 10),
                                2,
                                EquipmentSlotGroup.MAINHAND
                        )).build(FAST_HANDS.location()));

        registerable.register(STAGGER, Enchantment.enchantment(
                        Enchantment.definition(
                                itemLookup.getOrThrow(ItemTags.WEAPON_ENCHANTABLE),
                                5,
                                3,
                                Enchantment.dynamicCost(10, 10),
                                Enchantment.dynamicCost(15, 10),
                                2,
                                EquipmentSlotGroup.MAINHAND)
                ).withEffect(
                        EnchantmentEffectComponents.POST_ATTACK,
                        EnchantmentTarget.ATTACKER,
                        EnchantmentTarget.VICTIM,
                        new StaggerEnchantmentEffect()
                ).build(STAGGER.location())
        );

        registerable.register(VISCERAL, Enchantment.enchantment(
                        Enchantment.definition(
                                itemLookup.getOrThrow(ModTags.Items.GUN_ENCHANTABLE),
                                5,
                                3,
                                Enchantment.dynamicCost(10, 10),
                                Enchantment.dynamicCost(15, 10),
                                2,
                                EquipmentSlotGroup.MAINHAND
                        )).build(VISCERAL.location()));

        registerable.register(TETHER, Enchantment.enchantment(
                Enchantment.definition(
                        itemLookup.getOrThrow(ModTags.Items.GUN_ENCHANTABLE),
                        5,
                        2,
                        Enchantment.dynamicCost(12, 15),
                        Enchantment.dynamicCost(15, 10),
                        2,
                        EquipmentSlotGroup.MAINHAND
                )).build(TETHER.location()));

        registerable.register(RICOCHET, Enchantment.enchantment(
                Enchantment.definition(
                        itemLookup.getOrThrow(ModTags.Items.GUN_ENCHANTABLE),
                        2,
                        3,
                        Enchantment.dynamicCost(0, 25),
                        Enchantment.constantCost(75),
                        2,
                        EquipmentSlotGroup.MAINHAND
                )).exclusiveWith(enchantments.getOrThrow(ModTags.Enchantments.BULLET_COLLISION_EXCLUSIVE_SET))
                .build(RICOCHET.location()));

        registerable.register(PHANTOM_TRACE, Enchantment.enchantment(
                Enchantment.definition(
                        itemLookup.getOrThrow(ModTags.Items.GUN_ENCHANTABLE),
                        2,
                        3,
                        Enchantment.dynamicCost(0, 25),
                        Enchantment.constantCost(75),
                        2,
                        EquipmentSlotGroup.MAINHAND
                )).build(PHANTOM_TRACE.location()));

        registerable.register(FROSTSILVER, Enchantment.enchantment(
                Enchantment.definition(
                        itemLookup.getOrThrow(ModTags.Items.GUN_ENCHANTABLE),
                        5,
                        2,
                        Enchantment.dynamicCost(10, 10),
                        Enchantment.dynamicCost(15, 10),
                        2,
                        EquipmentSlotGroup.MAINHAND
                )).build(FROSTSILVER.location()));

        registerable.register(BLIGHT_CARRIER, Enchantment.enchantment(
                Enchantment.definition(
                        itemLookup.getOrThrow(ModTags.Items.GUN_ENCHANTABLE),
                        2,
                        2,
                        Enchantment.dynamicCost(10, 10),
                        Enchantment.dynamicCost(15, 10),
                        2,
                        EquipmentSlotGroup.MAINHAND
                )).build(BLIGHT_CARRIER.location()));

        registerable.register(MISFIRE_CURSE, Enchantment.enchantment(
                Enchantment.definition(
                        itemLookup.getOrThrow(ModTags.Items.GUN_ENCHANTABLE),
                        2,
                        1,
                        Enchantment.constantCost(25),
                        Enchantment.constantCost(50),
                        2,
                        EquipmentSlotGroup.MAINHAND
                )).build(MISFIRE_CURSE.location()));

        registerable.register(CHAIN_LIGHTNING, Enchantment.enchantment(
                Enchantment.definition(
                        itemLookup.getOrThrow(ModTags.Items.GUN_ENCHANTABLE),
                        2,
                        3,
                        Enchantment.dynamicCost(0, 20),
                        Enchantment.constantCost(75),
                        2,
                        EquipmentSlotGroup.MAINHAND
                )).build(CHAIN_LIGHTNING.location()));

        registerable.register(EXPLOSIVE_ROUNDS, Enchantment.enchantment(
                Enchantment.definition(
                        itemLookup.getOrThrow(ModTags.Items.GUN_ENCHANTABLE),
                        1,
                        3,
                        Enchantment.dynamicCost(0, 10),
                        Enchantment.dynamicCost(15, 10),
                        2,
                        EquipmentSlotGroup.MAINHAND
                )).build(EXPLOSIVE_ROUNDS.location()));

        registerable.register(ETHEREAL, Enchantment.enchantment(
                Enchantment.definition(
                        itemLookup.getOrThrow(ModTags.Items.GUN_ENCHANTABLE),
                        1,
                        1,
                        Enchantment.dynamicCost(0, 25),
                        Enchantment.dynamicCost(50, 25),
                        2,
                        EquipmentSlotGroup.MAINHAND
                )).exclusiveWith(enchantments.getOrThrow(ModTags.Enchantments.BULLET_COLLISION_EXCLUSIVE_SET))
                .build(ETHEREAL.location()));
    }

    public static MapCodec<? extends EnchantmentEntityEffect> registerEntityEffect(String name, MapCodec<? extends EnchantmentEntityEffect> codec) {
        return Registry.register(BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE, ResourceLocation.parse(name), codec);
    }

    public static void init() {
        DISABLED_ENCHANTMENTS.put(FAST_HANDS, ConfigConstructor.disable_enchantment_fast_hands);
        DISABLED_ENCHANTMENTS.put(VISCERAL, ConfigConstructor.disable_enchantment_posture_breaker);
        DISABLED_ENCHANTMENTS.put(STAGGER, ConfigConstructor.disable_enchantment_stagger);
        DISABLED_ENCHANTMENTS.put(ETHEREAL, ConfigConstructor.disable_enchantment_ethereal_ammunition);
        DISABLED_ENCHANTMENTS.put(EXPLOSIVE_ROUNDS, ConfigConstructor.disable_enchantment_explosive_rounds);
        DISABLED_ENCHANTMENTS.put(CHAIN_LIGHTNING, ConfigConstructor.disable_enchantment_chain_lightning);
        DISABLED_ENCHANTMENTS.put(MISFIRE_CURSE, ConfigConstructor.disable_enchantment_misfire_curse);
        DISABLED_ENCHANTMENTS.put(BLIGHT_CARRIER, ConfigConstructor.disable_enchantment_blight_carrier);
        DISABLED_ENCHANTMENTS.put(FROSTSILVER, ConfigConstructor.disable_enchantment_frostsilver);
        DISABLED_ENCHANTMENTS.put(PHANTOM_TRACE, ConfigConstructor.disable_enchantment_phantom_trace);
        DISABLED_ENCHANTMENTS.put(TETHER, ConfigConstructor.disable_enchantment_tether);
        DISABLED_ENCHANTMENTS.put(RICOCHET, ConfigConstructor.disable_enchantment_ricochet);
    }
}
