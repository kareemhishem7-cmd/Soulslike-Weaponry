package net.soulsweaponry.client.model.item;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.sword.DarkinBlade;
import com.geckolib.model.GeoModel;

public class DarkinBladeModel extends GeoModel<DarkinBlade> {

    @Override
    public Identifier getAnimationResource(DarkinBlade animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/darkin_blade.animation.json");
    }

    @Override
    public Identifier getModelResource(DarkinBlade object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/darkin_blade.geo.json");
    }

    @Override
    public Identifier getTextureResource(DarkinBlade object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/darkin_blade_textures.png");
    }
    
}
