package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.CometSpearEntity;
import software.bernie.geckolib.model.GeoModel;

public class CometSpearModel extends GeoModel<CometSpearEntity> {

    @Override
    public ResourceLocation getAnimationResource(CometSpearEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, null);
    }

    @Override
    public ResourceLocation getModelResource(CometSpearEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/comet_spear.geo.json");

    }

    @Override
    public ResourceLocation getTextureResource(CometSpearEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/comet_spear.png");
    }
    
}
