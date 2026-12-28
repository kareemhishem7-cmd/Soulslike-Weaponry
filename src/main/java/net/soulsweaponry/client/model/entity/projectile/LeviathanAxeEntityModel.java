package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.LeviathanAxeEntity;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class LeviathanAxeEntityModel extends GeoModel<LeviathanAxeEntity> {

    @Override
    public Identifier getAnimationResource(LeviathanAxeEntity animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/leviathan_axe.animation.json");
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/leviathan_axe.geo.json");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/leviathan_axe.png");
    }
    
}
