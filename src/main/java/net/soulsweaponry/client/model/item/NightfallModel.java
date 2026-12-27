package net.soulsweaponry.client.model.item;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.hammer.Nightfall;
import software.bernie.geckolib.model.GeoModel;

public class NightfallModel extends GeoModel<Nightfall> {

    @Override
    public ResourceLocation getAnimationResource(Nightfall animatable) {
        return null;
    }

    @Override
    public ResourceLocation getModelResource(Nightfall object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/nightfall.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(Nightfall object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/nightfall.png");
    }
    
}
