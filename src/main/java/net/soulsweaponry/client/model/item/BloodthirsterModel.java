package net.soulsweaponry.client.model.item;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.sword.Bloodthirster;
import software.bernie.geckolib.model.GeoModel;

public class BloodthirsterModel extends GeoModel<Bloodthirster> {

    @Override
    public ResourceLocation getAnimationResource(Bloodthirster animatable) {
        return null;
    }

    @Override
    public ResourceLocation getModelResource(Bloodthirster object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/bloodthirster.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(Bloodthirster object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/bloodthirster_textures.png");
    }
}
