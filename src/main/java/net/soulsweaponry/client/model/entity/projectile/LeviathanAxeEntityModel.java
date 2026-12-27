package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.LeviathanAxeEntity;
import software.bernie.geckolib.model.GeoModel;

public class LeviathanAxeEntityModel extends GeoModel<LeviathanAxeEntity> {

    @Override
    public ResourceLocation getAnimationResource(LeviathanAxeEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/leviathan_axe.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(LeviathanAxeEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/leviathan_axe.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(LeviathanAxeEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/leviathan_axe.png");
    }
    
}
