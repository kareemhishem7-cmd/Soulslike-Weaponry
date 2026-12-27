package net.soulsweaponry.client.model.item;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.sword.Dawnbreaker;
import software.bernie.geckolib.model.GeoModel;

public class DawnbreakerModel extends GeoModel<Dawnbreaker> {

    @Override
    public ResourceLocation getAnimationResource(Dawnbreaker animatable) {
        return null;
    }

    @Override
    public ResourceLocation getModelResource(Dawnbreaker object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/dawnbreaker.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(Dawnbreaker object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/dawnbreaker_texture.png");
    }
    
}
