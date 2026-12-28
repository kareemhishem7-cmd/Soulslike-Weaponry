package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.WitheredDemon;
import com.geckolib.model.DefaultedEntityGeoModel;

public class WitheredDemonModel extends DefaultedEntityGeoModel<WitheredDemon> {

    public WitheredDemonModel() {
        super(Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "withered_demon"), true);
    }
}
