package net.soulsweaponry.client.renderer.armor;

import net.minecraft.world.item.Item;
import net.soulsweaponry.client.model.armor.ChaosSetModel;
import com.geckolib.animatable.GeoItem;
import com.geckolib.renderer.GeoArmorRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

public class ChaosSetRenderer<T extends Item & GeoItem> extends GeoArmorRenderer<T, HumanoidRenderState> {

    public ChaosSetRenderer() {
        super(new ChaosSetModel<>());
    }
}
