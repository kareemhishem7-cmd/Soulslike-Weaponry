package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.FrostGiant;
import com.geckolib.model.DefaultedEntityGeoModel;

public class FrostGiantModel extends DefaultedEntityGeoModel<FrostGiant> {

    public FrostGiantModel() {
        super(Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "frost_giant"), true);
    }
}
