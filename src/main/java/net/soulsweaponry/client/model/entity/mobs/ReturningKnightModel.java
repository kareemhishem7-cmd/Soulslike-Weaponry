package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.ReturningKnight;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class ReturningKnightModel extends DefaultedEntityGeoModel<ReturningKnight> {

    public ReturningKnightModel() {
        super(ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "returning_knight"), true);
    }
}
