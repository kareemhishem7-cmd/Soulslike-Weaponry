package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.noclip.NightsEdge;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class NightsEdgeModel extends GeoModel<NightsEdge> {

    @Override
    public Identifier getAnimationResource(NightsEdge animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/nights_edge.animation.json");
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/nights_edge.geo.json");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/nights_edge.png");
    }
}
