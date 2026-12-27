package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.DraupnirSpearEntity;
import software.bernie.geckolib.model.GeoModel;

public class DraupnirSpearEntityModel extends GeoModel<DraupnirSpearEntity> {

    @Override
    public ResourceLocation getAnimationResource(DraupnirSpearEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/draupnir_spear.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(DraupnirSpearEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/draupnir_spear.geo.json");

    }

    @Override
    public ResourceLocation getTextureResource(DraupnirSpearEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/draupnir_spear.png");
    }
}
