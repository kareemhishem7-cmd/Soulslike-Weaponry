package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.DraugrBoss;
import com.geckolib.model.DefaultedEntityGeoModel;

public class DraugrBossModel extends DefaultedEntityGeoModel<DraugrBoss> {

    public DraugrBossModel() {
        super(Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "draugr_boss"), true);
    }
}
