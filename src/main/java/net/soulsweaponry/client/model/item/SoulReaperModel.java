package net.soulsweaponry.client.model.item;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.scythe.SoulReaper;
import com.geckolib.model.GeoModel;

public class SoulReaperModel extends GeoModel<SoulReaper> {

    @Override
    public Identifier getAnimationResource(SoulReaper animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/soul_reaper.animation.json");
    }

    @Override
    public Identifier getModelResource(SoulReaper object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/soul_reaper.geo.json");
    }

    @Override
    public Identifier getTextureResource(SoulReaper object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/soul_reaper.png");
    }
    
}
