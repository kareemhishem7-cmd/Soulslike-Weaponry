package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.NightShade;
import com.geckolib.model.DefaultedEntityGeoModel;

public class NightShadeModel extends DefaultedEntityGeoModel<NightShade> {

    public NightShadeModel() {
        super(Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "night_shade"), true);
    }
}
