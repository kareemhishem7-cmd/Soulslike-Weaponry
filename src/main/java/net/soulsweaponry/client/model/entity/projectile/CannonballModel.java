package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.Cannonball;
import com.geckolib.model.GeoModel;

public class CannonballModel extends GeoModel<Cannonball> {

    @Override
    public Identifier getAnimationResource(Cannonball animatable) {
        return null;
    }

    @Override
    public Identifier getModelResource(Cannonball object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/cannonball.geo.json");
    }

    @Override
    public Identifier getTextureResource(Cannonball object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/cannonball_texture.png");
    }
    
}
