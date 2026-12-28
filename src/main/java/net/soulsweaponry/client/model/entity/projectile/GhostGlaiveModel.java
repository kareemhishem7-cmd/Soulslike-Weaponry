package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.noclip.GhostGlaiveEntity;
import com.geckolib.model.GeoModel;

public class GhostGlaiveModel extends GeoModel<GhostGlaiveEntity> {

    @Override
    public Identifier getAnimationResource(GhostGlaiveEntity animatable) {
        return null;
    }

    @Override
    public Identifier getModelResource(GhostGlaiveEntity object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/ghost_glaive.geo.json");
    }

    @Override
    public Identifier getTextureResource(GhostGlaiveEntity object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/ghost_glaive.png");
    }
    
}
