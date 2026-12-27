package net.soulsweaponry.client.model.armor;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.soulsweaponry.SoulsWeaponry;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.model.GeoModel;

public class WitheredArmorModel<T extends Item & GeoItem> extends GeoModel<T> {

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/withered_armor.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(T object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/withered_armor.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(T object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/armor/withered_armor.png");
    }
}