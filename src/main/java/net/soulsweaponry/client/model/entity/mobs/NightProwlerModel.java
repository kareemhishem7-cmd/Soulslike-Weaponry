package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.NightProwler;
import com.geckolib.model.DefaultedEntityGeoModel;

public class NightProwlerModel extends DefaultedEntityGeoModel<NightProwler> {

    public NightProwlerModel() {
        super(Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "night_prowler"), true);
    }
}
