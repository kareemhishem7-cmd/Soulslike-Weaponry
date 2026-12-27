package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.MjolnirProjectile;
import software.bernie.geckolib.model.GeoModel;

public class MjolnirProjectileModel extends GeoModel<MjolnirProjectile> {

    @Override
    public ResourceLocation getAnimationResource(MjolnirProjectile animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/mjolnir.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(MjolnirProjectile object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/mjolnir.geo.json");

    }

    @Override
    public ResourceLocation getTextureResource(MjolnirProjectile object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/mjolnir.png");
    }
}
