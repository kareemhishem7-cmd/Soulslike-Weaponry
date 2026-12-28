package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.CometSpearEntity;
import com.geckolib.model.GeoModel;

public class CometSpearModel extends GeoModel<CometSpearEntity> {

    @Override
    public Identifier getAnimationResource(CometSpearEntity animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, null);
    }

    @Override
    public Identifier getModelResource(CometSpearEntity object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/comet_spear.geo.json");

    }

    @Override
    public Identifier getTextureResource(CometSpearEntity object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/comet_spear.png");
    }
    
}
