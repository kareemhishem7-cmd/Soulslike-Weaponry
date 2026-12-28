package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.ChaosMonarch;
import com.geckolib.model.DefaultedEntityGeoModel;

public class ChaosMonarchModel extends DefaultedEntityGeoModel<ChaosMonarch> {

    public ChaosMonarchModel() {
        super(Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "chaos_monarch"), true);
    }
}
