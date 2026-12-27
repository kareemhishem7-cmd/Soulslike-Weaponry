package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.noclip.FlamePillar;
import software.bernie.geckolib.model.GeoModel;

public class FlamePillarModel extends GeoModel<FlamePillar> {

    @Override
    public ResourceLocation getAnimationResource(FlamePillar animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/holy_moonlight_pillar.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(FlamePillar object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/holy_moonlight_pillar.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(FlamePillar object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/flame_pillar.png");
    }
}
