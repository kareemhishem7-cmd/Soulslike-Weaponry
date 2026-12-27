package net.soulsweaponry.client.model.armor;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.soulsweaponry.SoulsWeaponry;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.model.GeoModel;

public class EChaosArmorModel<T extends Item & GeoItem> extends GeoModel<T> {

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/chaos_armor.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(T object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/chaos_armor.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(T object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/armor/enhanced_chaos_armor.png");
    }
}