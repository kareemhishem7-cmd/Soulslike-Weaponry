package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.ChaosOrbEntity;
import software.bernie.geckolib.model.GeoModel;

public class ChaosOrbModel extends GeoModel<ChaosOrbEntity> {

    @Override
    public ResourceLocation getAnimationResource(ChaosOrbEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/chaos_orb.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(ChaosOrbEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/chaos_orb.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ChaosOrbEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/chaos_orb_0.png");
    }
}
