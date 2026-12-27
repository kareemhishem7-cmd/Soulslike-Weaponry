package net.soulsweaponry.client.model.item;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.spear.CometSpear;
import software.bernie.geckolib.model.GeoModel;

public class CometSpearItemModel extends GeoModel<CometSpear> {
    @Override
    public ResourceLocation getModelResource(CometSpear object)
    {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/comet_spear.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(CometSpear object)
    {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/comet_spear.png");
    }

    @Override
    public ResourceLocation getAnimationResource(CometSpear object)
    {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, null);
    }
}
