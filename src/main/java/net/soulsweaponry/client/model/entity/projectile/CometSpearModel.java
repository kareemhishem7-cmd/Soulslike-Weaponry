package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.CometSpearEntity;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class CometSpearModel extends GeoModel<CometSpearEntity> {

    @Override
    public Identifier getAnimationResource(CometSpearEntity animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, null);
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/comet_spear.geo.json");

    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/comet_spear.png");
    }
    
}
