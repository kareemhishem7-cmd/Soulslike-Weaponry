package net.soulsweaponry.client.model.item;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.spear.CometSpear;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class CometSpearItemModel extends GeoModel<CometSpear> {
    @Override
    public Identifier getModelResource(GeoRenderState renderState)
    {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/comet_spear.geo.json");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState)
    {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/comet_spear.png");
    }

    @Override
    public Identifier getAnimationResource(CometSpear object)
    {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, null);
    }
}
