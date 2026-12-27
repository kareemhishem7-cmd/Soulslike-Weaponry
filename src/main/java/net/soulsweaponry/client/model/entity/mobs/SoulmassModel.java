package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.Soulmass;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class SoulmassModel extends DefaultedEntityGeoModel<Soulmass> {

    public SoulmassModel() {
        super(ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "soulmass"), true);
    }
}
