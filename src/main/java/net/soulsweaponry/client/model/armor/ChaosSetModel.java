package net.soulsweaponry.client.model.armor;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.soulsweaponry.SoulsWeaponry;
import com.geckolib.animatable.GeoItem;
import com.geckolib.model.GeoModel;

public class ChaosSetModel<T extends Item & GeoItem> extends GeoModel<T> {

    @Override
    public Identifier getAnimationResource(T animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/chaos_monarch.animation.json");
    }

    @Override
    public Identifier getModelResource(T object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/chaos_set.geo.json");
    }

    @Override
    public Identifier getTextureResource(T object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/armor/chaos_set_texture.png");
    }
    
}
