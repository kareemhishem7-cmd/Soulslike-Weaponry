package net.soulsweaponry.client.renderer.entity.mobs;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.soulsweaponry.client.SoulsWeaponryClient;
import net.soulsweaponry.client.model.entity.mobs.NightProwlerModel;
import net.soulsweaponry.entity.ai.goal.NightProwlerGoal;
import net.soulsweaponry.entity.mobs.NightProwler;
import net.soulsweaponry.util.CustomDeathHandler;
import org.joml.Matrix4f;

public class NightProwlerRenderer extends GeoEntityRenderer<NightProwler, EntityRenderState> {

    private static final DataTicket<Boolean> RENDER_PORTAL = DataTicket.create("soulsweapons_np_portal", Boolean.class);
    private static final DataTicket<Float> PORTAL_RADIUS = DataTicket.create("soulsweapons_np_portal_rad", Float.class);

    int[] rgbColorOne = {54, 122, 156};
    int[] rgbColorTwo = {147, 188, 210};
    int[] rgbColorThree = {221, 255, 254};
    int[] rgbColorFour = {235, 185, 232};
    double[] translation = {0, 3, 0};

    public NightProwlerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new NightProwlerModel());
        this.shadowRadius = 1F;
    }

    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0f;
    }

    @Override
    public void addRenderData(NightProwler entity, Void relatedObject, EntityRenderState renderState, float partialTick) {
        super.addRenderData(entity, relatedObject, renderState, partialTick);
        renderState.addGeckolibData(CustomDeathHandler.DEATH_TICKS, entity.deathTicks);
        boolean portal = this.shouldRenderPortal(entity);
        renderState.addGeckolibData(RENDER_PORTAL, portal);
        if (portal) {
            renderState.addGeckolibData(PORTAL_RADIUS, calculatePortalRadius(NightProwlerGoal.PORTAL_RADIUS, entity.getOpenPortalTicks(), partialTick));
        }
    }

    @Override
    public void submit(EntityRenderState renderState, PoseStack stack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        super.submit(renderState, stack, collector, cameraState);
        int deathTicks = renderState.getOrDefaultGeckolibData(CustomDeathHandler.DEATH_TICKS, 0);
        CustomDeathHandler.submitDeathLight(stack, collector, this.translation, deathTicks, renderState.getPartialTick(),
                this.rgbColorOne, this.rgbColorTwo, this.rgbColorThree, this.rgbColorFour);

        if (renderState.getOrDefaultGeckolibData(RENDER_PORTAL, false)) {
            float radius = renderState.getOrDefaultGeckolibData(PORTAL_RADIUS, 0f);
            stack.pushPose();
            stack.translate(0, this.getBottomYOffset(), 0);
            collector.submitCustomGeometry(stack, this.getLayer(), (pose, vertexConsumer) ->
                    renderCircle(pose.pose(), vertexConsumer, radius, 32));
            stack.popPose();
        }
    }

    public static float calculatePortalRadius(float maxRadius, float ticks, float partialTicks) {
        float smoothTicks = ticks + partialTicks;
        if (smoothTicks < 0f) {
            return 0f;
        } else if (smoothTicks <= 30f) {
            return maxRadius * (smoothTicks / 30f);
        } else if (smoothTicks <= 190f) {
            return maxRadius;
        } else if (smoothTicks <= 200f) {
            return maxRadius * (1f - (smoothTicks - 190f) / 10f);
        } else {
            return 0f;
        }
    }

    private void renderCircle(Matrix4f matrix, VertexConsumer vertexConsumer, float radius, int segments) {
        int rings = 8;
        float epsilon = 0.01f;
        for (int ring = 0; ring < rings; ring++) {
            float innerRadius = (ring == 0) ? epsilon : (radius * ring / rings);
            float outerRadius = radius * (ring + 1) / rings;
            for (int seg = 0; seg < segments; seg++) {
                double angle1 = 2 * Math.PI * seg / segments;
                double angle2 = 2 * Math.PI * (seg + 1) / segments;
                float innerX1 = (float) (innerRadius * Math.cos(angle1));
                float innerZ1 = (float) (innerRadius * Math.sin(angle1));
                float innerX2 = (float) (innerRadius * Math.cos(angle2));
                float innerZ2 = (float) (innerRadius * Math.sin(angle2));
                float outerX1 = (float) (outerRadius * Math.cos(angle1));
                float outerZ1 = (float) (outerRadius * Math.sin(angle1));
                float outerX2 = (float) (outerRadius * Math.cos(angle2));
                float outerZ2 = (float) (outerRadius * Math.sin(angle2));
                vertexConsumer.addVertex(matrix, innerX1, 0, innerZ1);
                vertexConsumer.addVertex(matrix, outerX1, 0, outerZ1);
                vertexConsumer.addVertex(matrix, outerX2, 0, outerZ2);
                vertexConsumer.addVertex(matrix, innerX2, 0, innerZ2);
            }
        }
    }

    @Override
    public boolean shouldRender(NightProwler entity, Frustum frustum, double x, double y, double z) {
        return this.shouldRenderPortal(entity) || super.shouldRender(entity, frustum, x, y, z);
    }

    protected float getBottomYOffset() {
        return 8f;
    }

    protected RenderType getLayer() {
        return SoulsWeaponryClient.NIGHT_PROWLER_PORTAL;
    }

    private boolean shouldRenderPortal(NightProwler entity) {
        return entity.getAttackAnimation().equals(NightProwler.Attacks.ECLIPSE) && entity.getParticleState() == 4;
    }
}
