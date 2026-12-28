package net.soulsweaponry.client.renderer.entity.projectile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.client.model.entity.projectile.MoltenMetalModel;
import net.soulsweaponry.entity.projectile.noclip.MoltenMetal;

public class MoltenMetalRenderer extends GeoEntityRenderer<MoltenMetal, EntityRenderState> {

    private static final DataTicket<Float> WIDTH = DataTicket.create("soulsweapons_molten_w", Float.class);
    private static final DataTicket<Float> HEIGHT = DataTicket.create("soulsweapons_molten_h", Float.class);

    public MoltenMetalRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new MoltenMetalModel());
        this.shadowRadius = 0f;
    }

    @Override
    public void addRenderData(MoltenMetal animatable, Void relatedObject, EntityRenderState renderState, float partialTick) {
        super.addRenderData(animatable, relatedObject, renderState, partialTick);
        renderState.addGeckolibData(WIDTH, animatable.getBoundingBoxWidth());
        renderState.addGeckolibData(HEIGHT, animatable.getBoundingBoxHeight() + 0.8f);
    }

    @Override
    public void scaleModelForRender(RenderPassInfo<EntityRenderState> renderPassInfo, float widthScale, float heightScale) {
        float width = renderPassInfo.getOrDefaultGeckolibData(WIDTH, 1f);
        float height = renderPassInfo.getOrDefaultGeckolibData(HEIGHT, 1f);
        renderPassInfo.poseStack().scale(width, height, width);
        super.scaleModelForRender(renderPassInfo, widthScale, heightScale);
    }

    @Override
    public RenderType getRenderType(EntityRenderState renderState, Identifier texture) {
        return RenderTypes.entityTranslucentEmissive(texture);
    }
}
