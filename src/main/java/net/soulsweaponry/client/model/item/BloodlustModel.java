package net.soulsweaponry.client.model.item;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.katana.Bloodlust;
import software.bernie.geckolib.model.GeoModel;

public class BloodlustModel extends GeoModel<Bloodlust> {

    @Override
    public ResourceLocation getAnimationResource(Bloodlust animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/bloodlust.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(Bloodlust object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/bloodlust.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(Bloodlust object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/bloodlust.png");
    }
    
}
