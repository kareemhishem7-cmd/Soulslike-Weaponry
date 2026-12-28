package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.ReturningKnight;
import com.geckolib.model.DefaultedEntityGeoModel;

public class ReturningKnightModel extends DefaultedEntityGeoModel<ReturningKnight> {

    public ReturningKnightModel() {
        super(Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "returning_knight"), true);
    }
}
