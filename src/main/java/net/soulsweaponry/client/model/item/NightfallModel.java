package net.soulsweaponry.client.model.item;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.hammer.Nightfall;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class NightfallModel extends GeoModel<Nightfall> {

    @Override
    public Identifier getAnimationResource(Nightfall animatable) {
        return null;
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/nightfall.geo.json");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/nightfall.png");
    }
    
}
