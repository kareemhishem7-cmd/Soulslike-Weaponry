package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.NightSkull;
import software.bernie.geckolib.model.GeoModel;

public class NightSkullModel extends GeoModel<NightSkull> {

    @Override
    public ResourceLocation getAnimationResource(NightSkull animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/night_skull.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(NightSkull object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/night_skull.geo.json");

    }

    @Override
    public ResourceLocation getTextureResource(NightSkull object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/night_skull.png");
    }
}
