package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.ChaosOrbEntity;
import com.geckolib.model.GeoModel;

public class ChaosOrbModel extends GeoModel<ChaosOrbEntity> {

    @Override
    public Identifier getAnimationResource(ChaosOrbEntity animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/chaos_orb.animation.json");
    }

    @Override
    public Identifier getModelResource(ChaosOrbEntity object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/chaos_orb.geo.json");
    }

    @Override
    public Identifier getTextureResource(ChaosOrbEntity object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/chaos_orb_0.png");
    }
}
