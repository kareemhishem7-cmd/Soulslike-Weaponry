package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.soulsweaponry.client.model.entity.mobs.FreyrSwordEntityModel;
import net.soulsweaponry.entity.mobs.FreyrSwordEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class FreyrSwordEntityRenderer extends GeoEntityRenderer<FreyrSwordEntity> {

    public FreyrSwordEntityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new FreyrSwordEntityModel());
    }
}
