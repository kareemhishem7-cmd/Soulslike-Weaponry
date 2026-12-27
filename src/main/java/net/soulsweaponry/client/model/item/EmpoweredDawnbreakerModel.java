package net.soulsweaponry.client.model.item;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.sword.EmpoweredDawnbreaker;
import software.bernie.geckolib.model.GeoModel;

public class EmpoweredDawnbreakerModel extends GeoModel<EmpoweredDawnbreaker> {

    @Override
    public ResourceLocation getModelResource(EmpoweredDawnbreaker animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/empowered_dawnbreaker.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(EmpoweredDawnbreaker animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/empowered_dawnbreaker.png");
    }

    @Override
    public ResourceLocation getAnimationResource(EmpoweredDawnbreaker animatable) {
        return null;
    }
}