package net.soulsweaponry.client.model.item;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.sword.FreyrSword;
import software.bernie.geckolib.model.GeoModel;

public class FreyrSwordItemModel extends GeoModel<FreyrSword> {

    @Override
    public ResourceLocation getAnimationResource(FreyrSword animatable) {
        return null;
    }

    @Override
    public ResourceLocation getModelResource(FreyrSword object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/freyr_sword_item.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(FreyrSword object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/freyr_sword.png");
    }
    
}
