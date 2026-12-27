package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.RimeSpectre;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class RimeSpectreModel extends DefaultedEntityGeoModel<RimeSpectre> {

    public RimeSpectreModel() {
        super(ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "rime_spectre"), true);
    }
}
