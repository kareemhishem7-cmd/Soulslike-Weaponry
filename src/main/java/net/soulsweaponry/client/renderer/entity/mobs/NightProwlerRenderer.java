package net.soulsweaponry.client.renderer.entity.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.soulsweaponry.client.SoulsWeaponryClient;
import net.soulsweaponry.client.model.entity.mobs.NightProwlerModel;
import net.soulsweaponry.entity.ai.goal.NightProwlerGoal;
import net.soulsweaponry.entity.mobs.NightProwler;
import net.soulsweaponry.util.CustomDeathHandler;
import org.joml.Matrix4f;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class NightProwlerRenderer extends GeoEntityRenderer<NightProwler, EntityRenderState> {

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
    public void render(NightProwler entity, float entityYaw, float partialTicks, PoseStack stack,
            MultiBufferSource bufferIn, int packedLightIn) {
        super.render(entity, entityYaw, partialTicks, stack, bufferIn, packedLightIn);
        //TODO find other method
        CustomDeathHandler.renderDeathLight(entity, entityYaw, partialTicks, stack, this.translation, bufferIn, packedLightIn, 
            entity.deathTicks, this.rgbColorOne, this.rgbColorTwo, this.rgbColorThree, this.rgbColorFour);

        if (this.shouldRenderPortal(entity)) {
            stack.pushPose();
            stack.translate(0, this.getBottomYOffset(), 0);
            Matrix4f matrix = stack.last().pose();
            VertexConsumer vertexConsumer = bufferIn.getBuffer(this.getLayer());
            float radius = calculatePortalRadius(NightProwlerGoal.PORTAL_RADIUS, entity.getOpenPortalTicks(), partialTicks);
            int segments = 32; // more = smoother
            renderCircle(matrix, vertexConsumer, radius, segments);
            stack.popPose();
        }
    }

    /**
     * Calculates the portal radius based on the current tick count and partial ticks.
     * - From 0 to 30 ticks, the radius increases linearly from 0 to maxRadius.
     * - From 100 to 190 ticks, the radius stays constant at maxRadius.
     * - From 190 to 200 ticks, the radius decreases linearly from maxRadius to 0.
     * - For ticks beyond 200, the radius remains 0.
     *
     * @param maxRadius  The maximum portal radius (16f in your case).
     * @param ticks      The discrete tick count.
     * @param partialTicks The partial tick value (0 to 1) to smooth transitions.
     * @return The calculated portal radius.
     */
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

    /**
     * Renders a filled circle (a disk) as a series of quads.
     * The disk is built by dividing it into concentric rings and angular segments.
     * This approach submits vertices in groups of 4 (quads) so that the end portal render layer handles them properly.
     *
     * @param matrix         The transformation matrix.
     * @param vertexConsumer The vertex consumer from the render layer.
     * @param radius         The overall radius of the circle.
     * @param segments       The number of angular segments (more segments = smoother circle).
     */
    private void renderCircle(Matrix4f matrix, VertexConsumer vertexConsumer, float radius, int segments) {
        // Number of concentric rings (increase for a smoother fill)
        int rings = 8;
        // A small value to avoid a degenerate (zero-area) quad at the center
        float epsilon = 0.01f;

        // Loop over each ring
        for (int ring = 0; ring < rings; ring++) {
            // For the innermost ring, use epsilon instead of 0 to avoid degenerate quads.
            float innerRadius = (ring == 0) ? epsilon : (radius * ring / rings);
            float outerRadius = radius * (ring + 1) / rings;

            // Loop over each segment of the circle
            for (int seg = 0; seg < segments; seg++) {
                double angle1 = 2 * Math.PI * seg / segments;
                double angle2 = 2 * Math.PI * (seg + 1) / segments;

                // Calculate the positions for the inner ring vertices.
                float innerX1 = (float) (innerRadius * Math.cos(angle1));
                float innerZ1 = (float) (innerRadius * Math.sin(angle1));
                float innerX2 = (float) (innerRadius * Math.cos(angle2));
                float innerZ2 = (float) (innerRadius * Math.sin(angle2));

                // Calculate the positions for the outer ring vertices.
                float outerX1 = (float) (outerRadius * Math.cos(angle1));
                float outerZ1 = (float) (outerRadius * Math.sin(angle1));
                float outerX2 = (float) (outerRadius * Math.cos(angle2));
                float outerZ2 = (float) (outerRadius * Math.sin(angle2));

                // Submit the vertices for this quad.
                // The order is chosen so that the vertices wind correctly.
                vertexConsumer.addVertex(matrix, innerX1, 0, innerZ1);
                vertexConsumer.addVertex(matrix, outerX1, 0, outerZ1);
                vertexConsumer.addVertex(matrix, outerX2, 0, outerZ2);
                vertexConsumer.addVertex(matrix, innerX2, 0, innerZ2);
            }
        }
    }

    // Render entity regardless of camera frustum when doing ECLIPSE attack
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
