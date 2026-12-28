package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.FreyrSwordEntity;
import com.geckolib.model.GeoModel;

public class FreyrSwordEntityModel extends GeoModel<FreyrSwordEntity> {

    @Override
    public Identifier getAnimationResource(FreyrSwordEntity animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/freyr_sword.animation.json");
    }

    @Override
    public Identifier getModelResource(FreyrSwordEntity object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/freyr_sword.geo.json");

    }

    @Override
    public Identifier getTextureResource(FreyrSwordEntity object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/freyr_sword.png");
    }
    
}
