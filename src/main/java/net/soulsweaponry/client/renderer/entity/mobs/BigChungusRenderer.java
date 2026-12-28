package net.soulsweaponry.client.renderer.entity.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.BigChungusModel;
import net.soulsweaponry.client.registry.EntityModelLayerModRegistry;
import net.soulsweaponry.entity.mobs.BigChungus;

@Environment(EnvType.CLIENT)
public class BigChungusRenderer extends MobRenderer<BigChungus, BigChungusRenderer.State, BigChungusModel<BigChungusRenderer.State>> {

    public static class State extends LivingEntityRenderState {
        public BigChungus.ChungusStates chungusState = BigChungus.ChungusStates.NORMAL;
        public boolean aggressive;
    }

    public BigChungusRenderer(Context context) {
        super(context, new BigChungusModel<>(context.bakeLayer(EntityModelLayerModRegistry.BIG_CHUNGUS_LAYER)), 0.5f);
        this.addLayer(new RedEyesOverlay(this));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BigChungus entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.chungusState = entity.getState();
        state.aggressive = entity.isAggressive();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        String id = state.chungusState.equals(BigChungus.ChungusStates.NORMAL) ? "" : String.valueOf(state.chungusState).toLowerCase() + "_";
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/chungus/" + id + "big_chungus.png");
    }

    @Environment(EnvType.CLIENT)
    public static class RedEyesOverlay extends EyesLayer<State, BigChungusModel<State>> {

        private static final Identifier RED_EYES_TEXTURE = Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/chungus/red_eyes_overlay.png");

        public RedEyesOverlay(BigChungusRenderer renderer) {
            super(renderer);
        }

        @Override
        public RenderType renderType() {
            return RenderTypes.eyes(RED_EYES_TEXTURE);
        }

        @Override
        public void submit(PoseStack matrices, SubmitNodeCollector collector, int light, State state, float netHeadYaw, float headPitch) {
            if (state.aggressive) {
                super.submit(matrices, collector, light, state, netHeadYaw, headPitch);
            }
        }
    }
}
