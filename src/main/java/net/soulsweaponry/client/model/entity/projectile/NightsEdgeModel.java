package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.noclip.NightsEdge;
import software.bernie.geckolib.model.GeoModel;

public class NightsEdgeModel extends GeoModel<NightsEdge> {

    @Override
    public ResourceLocation getAnimationResource(NightsEdge animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/nights_edge.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(NightsEdge object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/nights_edge.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(NightsEdge object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/nights_edge.png");
    }
}
