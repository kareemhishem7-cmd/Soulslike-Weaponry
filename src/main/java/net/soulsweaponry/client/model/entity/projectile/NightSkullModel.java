package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.NightSkull;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class NightSkullModel extends GeoModel<NightSkull> {

    @Override
    public Identifier getAnimationResource(NightSkull animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/night_skull.animation.json");
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/night_skull.geo.json");

    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/night_skull.png");
    }
}
