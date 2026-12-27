package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.noclip.BlackflameExplosionEntity;
import software.bernie.geckolib.model.GeoModel;

public class BlackflameExplosionEntityModel extends GeoModel<BlackflameExplosionEntity> {

    @Override
    public ResourceLocation getAnimationResource(BlackflameExplosionEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/holy_moonlight_pillar.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(BlackflameExplosionEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/holy_moonlight_pillar.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(BlackflameExplosionEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/blackflame_explosion_entity.png");
    }
}
