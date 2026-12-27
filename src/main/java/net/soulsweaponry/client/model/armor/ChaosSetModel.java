package net.soulsweaponry.client.model.armor;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.soulsweaponry.SoulsWeaponry;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.model.GeoModel;

public class ChaosSetModel<T extends Item & GeoItem> extends GeoModel<T> {

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/chaos_monarch.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(T object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/chaos_set.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(T object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/armor/chaos_set_texture.png");
    }
    
}
