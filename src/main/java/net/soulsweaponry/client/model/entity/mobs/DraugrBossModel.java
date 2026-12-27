package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.DraugrBoss;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class DraugrBossModel extends DefaultedEntityGeoModel<DraugrBoss> {

    public DraugrBossModel() {
        super(ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "draugr_boss"), true);
    }
}
