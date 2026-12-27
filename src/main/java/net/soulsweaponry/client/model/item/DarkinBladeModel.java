package net.soulsweaponry.client.model.item;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.sword.DarkinBlade;
import software.bernie.geckolib.model.GeoModel;

public class DarkinBladeModel extends GeoModel<DarkinBlade> {

    @Override
    public ResourceLocation getAnimationResource(DarkinBlade animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/darkin_blade.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(DarkinBlade object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/darkin_blade.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(DarkinBlade object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/darkin_blade_textures.png");
    }
    
}
