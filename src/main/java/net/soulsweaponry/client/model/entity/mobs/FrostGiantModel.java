package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.FrostGiant;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class FrostGiantModel extends DefaultedEntityGeoModel<FrostGiant> {

    public FrostGiantModel() {
        super(ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "frost_giant"), true);
    }
}
