package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.soulsweaponry.client.model.entity.mobs.FreyrSwordEntityModel;
import net.soulsweaponry.entity.mobs.FreyrSwordEntity;
import com.geckolib.renderer.GeoEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class FreyrSwordEntityRenderer extends GeoEntityRenderer<FreyrSwordEntity, EntityRenderState> {

    public FreyrSwordEntityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new FreyrSwordEntityModel());
    }
}
