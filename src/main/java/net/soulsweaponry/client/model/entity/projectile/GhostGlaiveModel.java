package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.noclip.GhostGlaiveEntity;
import software.bernie.geckolib.model.GeoModel;

public class GhostGlaiveModel extends GeoModel<GhostGlaiveEntity> {

    @Override
    public ResourceLocation getAnimationResource(GhostGlaiveEntity animatable) {
        return null;
    }

    @Override
    public ResourceLocation getModelResource(GhostGlaiveEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/ghost_glaive.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(GhostGlaiveEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/ghost_glaive.png");
    }
    
}
