package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.FreyrSwordEntity;
import software.bernie.geckolib.model.GeoModel;

public class FreyrSwordEntityModel extends GeoModel<FreyrSwordEntity> {

    @Override
    public ResourceLocation getAnimationResource(FreyrSwordEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/freyr_sword.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(FreyrSwordEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/freyr_sword.geo.json");

    }

    @Override
    public ResourceLocation getTextureResource(FreyrSwordEntity object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/freyr_sword.png");
    }
    
}
