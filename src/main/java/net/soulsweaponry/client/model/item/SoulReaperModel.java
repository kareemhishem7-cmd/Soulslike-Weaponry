package net.soulsweaponry.client.model.item;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.scythe.SoulReaper;
import software.bernie.geckolib.model.GeoModel;

public class SoulReaperModel extends GeoModel<SoulReaper> {

    @Override
    public ResourceLocation getAnimationResource(SoulReaper animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/soul_reaper.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(SoulReaper object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/soul_reaper.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(SoulReaper object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/soul_reaper.png");
    }
    
}
