package net.soulsweaponry.client.model.item;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.scythe.ForlornScythe;
import software.bernie.geckolib.model.GeoModel;

public class ForlornScytheModel extends GeoModel<ForlornScythe> {

    @Override
    public ResourceLocation getAnimationResource(ForlornScythe animatable) {
        return null;
    }

    @Override
    public ResourceLocation getModelResource(ForlornScythe object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/forlorn_scythe.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ForlornScythe object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/forlorn_scythe.png");
    }
    
}
