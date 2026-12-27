package net.soulsweaponry.registry;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.player.Player;
import net.soulsweaponry.SoulsWeaponry;

public class AttributeRegistry {

    public static Holder<Attribute> POSTURE_BUILDUP_RESISTANCE;
    public static Holder<Attribute> BASE_POSTURE_INCREASE;
    public static Holder<Attribute> BLEED_BUILDUP_RESISTANCE;
    public static Holder<Attribute> BLEED_DAMAGE_RESISTANCE;
    public static Holder<Attribute> FROST_BUILDUP_RESISTANCE;
    public static Holder<Attribute> FROST_DAMAGE_RESISTANCE;

    public static void init() {
        POSTURE_BUILDUP_RESISTANCE = register("posture_buildup_resistance", 0.0, -10000.0, 10000.0);
        BASE_POSTURE_INCREASE = register("base_posture_increase", 0.0, -10000.0, 10000.0);
        BLEED_BUILDUP_RESISTANCE = register("bleed_buildup_resistance", 0.0, -10000.0, 10000.0);
        BLEED_DAMAGE_RESISTANCE = register("bleed_damage_resistance", 0.0, -10000.0, 10000.0);
        FROST_BUILDUP_RESISTANCE = register("frost_buildup_resistance", 0.0, -10000.0, 10000.0);
        FROST_DAMAGE_RESISTANCE = register("frost_damage_resistance", 0.0, -10000.0, 10000.0);

        AttributeSupplier.Builder playerAttrs =
                Player.createAttributes()
                        .add(AttributeRegistry.POSTURE_BUILDUP_RESISTANCE)
                        .add(AttributeRegistry.BASE_POSTURE_INCREASE)
                        .add(AttributeRegistry.BLEED_BUILDUP_RESISTANCE)
                        .add(AttributeRegistry.BLEED_DAMAGE_RESISTANCE)
                        .add(AttributeRegistry.FROST_BUILDUP_RESISTANCE)
                        .add(AttributeRegistry.FROST_DAMAGE_RESISTANCE);
        FabricDefaultAttributeRegistry.register(EntityType.PLAYER, playerAttrs);
    }

    public static Holder<Attribute> register(String id, double fallback, double min, double max) {
        return register(id, createClampedAttribute(id, fallback, min, max));
    }

    public static Holder<Attribute> register(String id, Attribute attribute) {
        return Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, id), attribute);
    }

    public static RangedAttribute createClampedAttribute(String attributeName, double fallback, double min, double max) {
        return new RangedAttribute("attribute." + SoulsWeaponry.ModId + "." + attributeName, fallback, min, max);
    }
}
