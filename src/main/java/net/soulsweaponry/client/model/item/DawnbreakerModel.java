package net.soulsweaponry.client.model.item;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.sword.Dawnbreaker;
import com.geckolib.model.GeoModel;

public class DawnbreakerModel extends GeoModel<Dawnbreaker> {

    @Override
    public Identifier getAnimationResource(Dawnbreaker animatable) {
        return null;
    }

    @Override
    public Identifier getModelResource(Dawnbreaker object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/dawnbreaker.geo.json");
    }

    @Override
    public Identifier getTextureResource(Dawnbreaker object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/dawnbreaker_texture.png");
    }
    
}
