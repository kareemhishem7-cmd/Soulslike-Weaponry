package net.soulsweaponry.client.model.item;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.hammer.Mjolnir;
import software.bernie.geckolib.model.GeoModel;

public class MjolnirItemModel extends GeoModel<Mjolnir> {

    @Override
    public ResourceLocation getAnimationResource(Mjolnir animatable) {
        return null;
    }

    @Override
    public ResourceLocation getModelResource(Mjolnir object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/mjolnir.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(Mjolnir object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/mjolnir.png");
    }
}
