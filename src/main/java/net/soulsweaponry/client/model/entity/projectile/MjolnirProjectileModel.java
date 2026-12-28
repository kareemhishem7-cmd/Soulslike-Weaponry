package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.MjolnirProjectile;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class MjolnirProjectileModel extends GeoModel<MjolnirProjectile> {

    @Override
    public Identifier getAnimationResource(MjolnirProjectile animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/mjolnir.animation.json");
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/mjolnir.geo.json");

    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/mjolnir.png");
    }
}
