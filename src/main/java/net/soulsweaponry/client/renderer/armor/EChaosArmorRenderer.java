package net.soulsweaponry.client.renderer.armor;

import net.minecraft.world.item.Item;
import net.soulsweaponry.client.model.armor.EChaosArmorModel;
import com.geckolib.animatable.GeoItem;
import com.geckolib.renderer.GeoArmorRenderer;

public class EChaosArmorRenderer<T extends Item & GeoItem> extends GeoArmorRenderer<T> {

    public EChaosArmorRenderer() {
        super(new EChaosArmorModel<>());
    }
}