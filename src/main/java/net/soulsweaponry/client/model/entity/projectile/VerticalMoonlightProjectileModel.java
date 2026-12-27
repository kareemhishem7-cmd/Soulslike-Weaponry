package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.MoonlightProjectile;
import software.bernie.geckolib.model.GeoModel;

public class VerticalMoonlightProjectileModel extends GeoModel<MoonlightProjectile> {

    @Override
    public ResourceLocation getAnimationResource(MoonlightProjectile animatable) {
        return null;
    }

    @Override
    public ResourceLocation getModelResource(MoonlightProjectile object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/vertical_moonlight_projectile.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(MoonlightProjectile object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/moonlight_projectile_big.png");
    }
}
