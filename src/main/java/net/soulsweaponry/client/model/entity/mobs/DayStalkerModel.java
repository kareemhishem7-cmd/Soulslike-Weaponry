package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.DayStalker;
import com.geckolib.model.DefaultedEntityGeoModel;

public class DayStalkerModel extends DefaultedEntityGeoModel<DayStalker> {

    public DayStalkerModel() {
        super(Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "day_stalker"), true);
    }
}
