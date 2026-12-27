package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.ShadowOrb;
import software.bernie.geckolib.model.GeoModel;

public class ShadowOrbModel extends GeoModel<ShadowOrb> {

    @Override
    public ResourceLocation getAnimationResource(ShadowOrb animatable) {
        return null;
    }

    @Override
    public ResourceLocation getModelResource(ShadowOrb object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/cannonball.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ShadowOrb object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/shadow_orb.png");
    }
    
}
