package net.soulsweaponry.client.model.item;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.sword.Bloodthirster;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class BloodthirsterModel extends GeoModel<Bloodthirster> {

    @Override
    public Identifier getAnimationResource(Bloodthirster animatable) {
        return null;
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/bloodthirster.geo.json");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/bloodthirster_textures.png");
    }
}
