package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.WarmthEntity;
import software.bernie.geckolib.model.GeoModel;

public class WarmthEntityModel extends GeoModel<WarmthEntity> {

    @Override
    public ResourceLocation getAnimationResource(WarmthEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/warmth_entity.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(WarmthEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/warmth_entity.geo.json");

    }

    @Override
    public ResourceLocation getTextureResource(WarmthEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/warmth_entity.png");
    }
}
