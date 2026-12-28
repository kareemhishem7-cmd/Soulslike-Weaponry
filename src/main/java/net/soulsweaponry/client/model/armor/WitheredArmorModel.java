package net.soulsweaponry.client.model.armor;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.soulsweaponry.SoulsWeaponry;
import com.geckolib.animatable.GeoItem;
import com.geckolib.model.GeoModel;

public class WitheredArmorModel<T extends Item & GeoItem> extends GeoModel<T> {

    @Override
    public Identifier getAnimationResource(T animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/withered_armor.animation.json");
    }

    @Override
    public Identifier getModelResource(T object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/withered_armor.geo.json");
    }

    @Override
    public Identifier getTextureResource(T object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/armor/withered_armor.png");
    }
}