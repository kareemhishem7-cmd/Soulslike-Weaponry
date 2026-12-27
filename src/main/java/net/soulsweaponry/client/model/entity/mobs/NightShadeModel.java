package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.NightShade;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class NightShadeModel extends DefaultedEntityGeoModel<NightShade> {

    public NightShadeModel() {
        super(ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "night_shade"), true);
    }
}
