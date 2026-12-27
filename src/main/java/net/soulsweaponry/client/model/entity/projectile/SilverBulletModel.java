package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.SilverBulletEntity;
import software.bernie.geckolib.model.GeoModel;

public class SilverBulletModel extends GeoModel<SilverBulletEntity> {

    @Override
    public ResourceLocation getAnimationResource(SilverBulletEntity animatable) {
        return null;
    }

    @Override
    public ResourceLocation getModelResource(SilverBulletEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/silver_bullet.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(SilverBulletEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/silver_bullet_texture.png");
    }
    
}
