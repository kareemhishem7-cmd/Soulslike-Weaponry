package net.soulsweaponry.client.renderer.item;

import net.soulsweaponry.client.model.item.LeviathanAxeModel;
import net.soulsweaponry.items.axe.LeviathanAxe;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;

public class LeviathanAxeRenderer extends GeoItemRenderer<LeviathanAxe> {

    public LeviathanAxeRenderer() {
        super(new LeviathanAxeModel());
        withRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
