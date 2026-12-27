package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.ChaosMonarch;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class ChaosMonarchModel extends DefaultedEntityGeoModel<ChaosMonarch> {

    public ChaosMonarchModel() {
        super(ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "chaos_monarch"), true);
    }
}
