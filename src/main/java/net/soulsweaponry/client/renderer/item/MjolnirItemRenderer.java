package net.soulsweaponry.client.renderer.item;

import net.soulsweaponry.client.model.item.MjolnirItemModel;
import net.soulsweaponry.items.hammer.Mjolnir;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;

public class MjolnirItemRenderer extends GeoItemRenderer<Mjolnir> {

    public MjolnirItemRenderer() {
        super (new MjolnirItemModel());
        withRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
