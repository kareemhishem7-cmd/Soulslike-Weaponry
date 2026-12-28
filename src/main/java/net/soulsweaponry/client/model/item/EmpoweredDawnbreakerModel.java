package net.soulsweaponry.client.model.item;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.sword.EmpoweredDawnbreaker;
import com.geckolib.model.GeoModel;

public class EmpoweredDawnbreakerModel extends GeoModel<EmpoweredDawnbreaker> {

    @Override
    public Identifier getModelResource(EmpoweredDawnbreaker animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/empowered_dawnbreaker.geo.json");
    }

    @Override
    public Identifier getTextureResource(EmpoweredDawnbreaker animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/empowered_dawnbreaker.png");
    }

    @Override
    public Identifier getAnimationResource(EmpoweredDawnbreaker animatable) {
        return null;
    }
}