package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.Cannonball;
import software.bernie.geckolib.model.GeoModel;

public class CannonballModel extends GeoModel<Cannonball> {

    @Override
    public ResourceLocation getAnimationResource(Cannonball animatable) {
        return null;
    }

    @Override
    public ResourceLocation getModelResource(Cannonball object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/cannonball.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(Cannonball object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/cannonball_texture.png");
    }
    
}
