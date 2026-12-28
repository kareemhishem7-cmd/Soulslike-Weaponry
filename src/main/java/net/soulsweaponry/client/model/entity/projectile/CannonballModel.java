package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.Cannonball;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class CannonballModel extends GeoModel<Cannonball> {

    @Override
    public Identifier getAnimationResource(Cannonball animatable) {
        return null;
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/cannonball.geo.json");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/cannonball_texture.png");
    }
    
}
