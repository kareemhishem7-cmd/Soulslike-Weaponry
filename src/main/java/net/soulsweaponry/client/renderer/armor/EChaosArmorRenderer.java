package net.soulsweaponry.client.renderer.armor;

import net.minecraft.world.item.Item;
import net.soulsweaponry.client.model.armor.EChaosArmorModel;
import com.geckolib.animatable.GeoItem;
import com.geckolib.renderer.GeoArmorRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

public class EChaosArmorRenderer<T extends Item & GeoItem> extends GeoArmorRenderer<T, HumanoidRenderState> {

    public EChaosArmorRenderer() {
        super(new EChaosArmorModel<>());
    }
}