package net.soulsweaponry.client.model.item;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.spear.DraupnirSpear;
import software.bernie.geckolib.model.GeoModel;

public class DraupnirSpearItemModel extends GeoModel<DraupnirSpear> {

    @Override
    public ResourceLocation getAnimationResource(DraupnirSpear animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/draupnir_spear.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(DraupnirSpear object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/draupnir_spear.geo.json");

    }

    @Override
    public ResourceLocation getTextureResource(DraupnirSpear object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/draupnir_spear.png");
    }
}
