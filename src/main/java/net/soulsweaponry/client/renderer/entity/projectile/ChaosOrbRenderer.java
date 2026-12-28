package net.soulsweaponry.client.renderer.entity.projectile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.projectile.ChaosOrbModel;
import net.soulsweaponry.entity.projectile.ChaosOrbEntity;

import java.util.Random;

public class ChaosOrbRenderer extends GeoEntityRenderer<ChaosOrbEntity, EntityRenderState> {

    public ChaosOrbRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ChaosOrbModel());
        withRenderLayer(new ChaosOrbColorLayer(this));
    }

    static class ChaosOrbColorLayer extends GeoRenderLayer<ChaosOrbEntity, Void, EntityRenderState> {

        private static final DataTicket<Integer> LAYER_INDEX = DataTicket.create("soulsweapons_chaos_orb_layer", Integer.class);
        private static final Identifier[] LAYERS = {
                Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/chaos_orb_1.png"),
                Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/chaos_orb_2.png"),
                Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/chaos_orb_3.png"),
                Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/chaos_orb_4.png"),
        };
        private int previousIndex = 0;

        public ChaosOrbColorLayer(GeoRenderer<ChaosOrbEntity, Void, EntityRenderState> entityRendererIn) {
            super(entityRendererIn);
        }

        @Override
        public void addRenderData(ChaosOrbEntity animatable, Void relatedObject, EntityRenderState renderState, float partialTick) {
            if (animatable.tickCount % 4 == 0) {
                this.previousIndex = new Random().nextInt(LAYERS.length);
            }
            renderState.addGeckolibData(LAYER_INDEX, this.previousIndex);
        }

        @Override
        public void submitRenderTask(RenderPassInfo<EntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
            int idx = renderPassInfo.getOrDefaultGeckolibData(LAYER_INDEX, 0);
            RenderType orbLayer = RenderTypes.entityTranslucent(LAYERS[idx]);
            getRenderer().submitRenderTasks(renderPassInfo, renderTasks, orbLayer);
        }
    }
}
