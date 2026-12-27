package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.GrowingFireball;
import software.bernie.geckolib.model.GeoModel;

public class GrowingFireballModel extends GeoModel<GrowingFireball> {

    @Override
    public ResourceLocation getAnimationResource(GrowingFireball animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/growing_fireball.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(GrowingFireball object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/growing_fireball.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(GrowingFireball object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/growing_fireball.png");
    }
}
