package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.Soulmass;
import com.geckolib.model.DefaultedEntityGeoModel;

public class SoulmassModel extends DefaultedEntityGeoModel<Soulmass> {

    public SoulmassModel() {
        super(Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "soulmass"), true);
    }
}
