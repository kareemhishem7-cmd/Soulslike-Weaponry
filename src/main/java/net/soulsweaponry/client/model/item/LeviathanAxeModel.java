package net.soulsweaponry.client.model.item;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.axe.LeviathanAxe;
import software.bernie.geckolib.model.GeoModel;

public class LeviathanAxeModel extends GeoModel<LeviathanAxe> {

    @Override
    public ResourceLocation getAnimationResource(LeviathanAxe animatable) {
        return null;
    }

    @Override
    public ResourceLocation getModelResource(LeviathanAxe object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/leviathan_axe.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(LeviathanAxe object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/leviathan_axe.png");
    }
    
}
