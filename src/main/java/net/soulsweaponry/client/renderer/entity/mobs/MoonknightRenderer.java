package net.soulsweaponry.client.renderer.entity.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.MoonknightModel;
import net.soulsweaponry.entity.mobs.Moonknight;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.util.CustomDeathHandler;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class MoonknightRenderer extends GeoEntityRenderer<Moonknight, EntityRenderState> {

    int[] rgbColorOne = {254, 200, 203};
    int[] rgbColorTwo = {254, 254, 218};
    int[] rgbColorThree = {106, 73, 156};
    int[] rgbColorFour = {176, 253, 252};
    double[] translation = {0, 4, 0};
    public static final Identifier CRYSTAL_BEAM_TEXTURE = Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/core_beam.png");
    private static final RenderType CRYSTAL_BEAM_LAYER = RenderType.entitySmoothCutout(CRYSTAL_BEAM_TEXTURE);
    private int currentTick = -1;
    private static final int FULLBRIGHT_LIGHT = 0xF000F0;
    
    public MoonknightRenderer(Context ctx) {
        super(ctx, new MoonknightModel());
        this.shadowRadius = 2.5F;
    }

    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0f;
    }

    @Override
    public boolean shouldRender(Moonknight entity, Frustum frustum, double x, double y, double z) {
        return entity.getCanBeam() || super.shouldRender(entity, frustum, x, y, z);
    }

    @Override
    public void render(Moonknight entity, float entityYaw, float partialTicks, PoseStack stack,
            MultiBufferSource bufferIn, int packedLightIn) {
        super.render(entity, entityYaw, partialTicks, stack, bufferIn, packedLightIn);
        //TODO find other method
        CustomDeathHandler.renderDeathLight(entity, entityYaw, partialTicks, stack, this.translation, bufferIn, packedLightIn, 
            entity.deathTicks, this.rgbColorOne, this.rgbColorTwo, this.rgbColorThree, this.rgbColorFour);

        BlockPos blockPos = entity.getBeamLocation();
        if (entity.getCanBeam() && blockPos != null && !entity.isDeadOrDying()) {
            float yOffset = 6f;
            float exactTarget = Mth.lerp(partialTicks, entity.prevBeamHeight, entity.getBeamHeight());
            if (exactTarget < entity.renderBeamHeight) {
                entity.renderBeamHeight = exactTarget;
            }
            entity.renderBeamHeight += (exactTarget - entity.renderBeamHeight) * 0.1f;

            float m = (float)blockPos.getX() + 0.5f;
            float n = blockPos.getY() + entity.renderBeamHeight;
            float o = (float)blockPos.getZ() + 0.5f;
            float p = (float)((double)m - entity.getX());
            float q = (float)((double)n - entity.getY());
            float r = (float)((double)o - entity.getZ());
            stack.translate(p, q, r);
            renderCoreBeam(-p, -q + yOffset, -r, partialTicks, entity.tickCount, stack, bufferIn, packedLightIn);
        }
    }

    private void renderCoreBeam(float dx, float dy, float dz, float tickDelta, int age, PoseStack matrices, MultiBufferSource consumers, int packedLight) {
        renderBeamRing(dx, dy, dz, tickDelta, age, matrices, consumers, packedLight, 1.0f, 255, 255, 255, 255);
        renderBeamRing(dx, dy, dz, tickDelta, age, matrices, consumers, packedLight, 0.8f, 200, 200, 255, 200);
        renderBeamRing(dx, dy, dz, tickDelta, age, matrices, consumers, packedLight, 0.4f, 255, 255, 255, 128);
    }

    private static void renderBeamRing(float dx, float dy, float dz, float tickDelta, int age, PoseStack matrices, MultiBufferSource consumers, int packedLight, float radiusScale, int r, int g, int b, int a) {
        VertexConsumer vb = consumers.getBuffer(CRYSTAL_BEAM_LAYER);
        float xzLen = Mth.sqrt(dx*dx + dz*dz);
        float vecLen = Mth.sqrt(dx*dx + dy*dy + dz*dz);

        matrices.pushPose();
        matrices.mulPose(Axis.YP.rotation((float)(-Math.atan2(dz,dx)) - 1.5707964f));
        matrices.mulPose(Axis.XP.rotation((float)(-Math.atan2(xzLen,dy)) - 1.5707964f));

        float vMin = 0.0f - ((age + tickDelta) * -0.05f);
        float vMax = vecLen/32.0f - ((age + tickDelta) * -0.05f);
        float prevX = 0, prevY = 0, prevU = 0;
        for (int i = 1; i <= 8; i++) {
            float theta = i * (Mth.PI * 2F) / 8F;
            float cx = Mth.sin(theta) * 0.75f * radiusScale;
            float cy = Mth.cos(theta) * 0.75f * radiusScale;
            float u = (float)i / 8F;
            vb.addVertex(matrices.last().pose(), prevX*radiusScale, prevY*radiusScale, 0)
                    .setColor(r, g, b, a).setUv(prevU, vMin).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULLBRIGHT_LIGHT)
                    .setNormal(matrices.last(), 0, -1, 0);

            vb.addVertex(matrices.last().pose(), prevX, prevY, vecLen)
                    .setColor(r, g, b, a).setUv(prevU, vMax).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULLBRIGHT_LIGHT)
                    .setNormal(matrices.last(), 0, -1, 0);

            vb.addVertex(matrices.last().pose(), cx, cy, vecLen)
                    .setColor(r, g, b, a).setUv(u, vMax).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULLBRIGHT_LIGHT)
                    .setNormal(matrices.last(), 0, -1, 0);

            vb.addVertex(matrices.last().pose(), cx*radiusScale, cy*radiusScale, 0)
                    .setColor(r, g, b, a).setUv(u, vMin).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULLBRIGHT_LIGHT)
                    .setNormal(matrices.last(), 0, -1, 0);

            prevX = cx; prevY = cy; prevU = u;
        }
        matrices.popPose();
    }

    @Override
    public void renderFinal(PoseStack poseStack, Moonknight animatable, BakedGeoModel model, @Nullable MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay, int color) {
        if (animatable.isPhaseTwo() && !animatable.isDeadOrDying() && (animatable.isSwordCharging())) {
            if (this.currentTick < 0 || this.currentTick != animatable.tickCount) {
                this.currentTick = animatable.tickCount;
                this.model.getBone("particle1").ifPresent(sword1 ->
                        this.model.getBone("particle2").ifPresent(sword2 -> {
                            RandomSource rand = animatable.getRandom();
                            Vector3d pos1 = sword1.getWorldPosition();
                            Vector3d pos2 = sword2.getWorldPosition();
                            int segments = 8;
                            for (int i = 0; i <= segments; i++) {
                                double t = i / (double) segments;
                                double interpolatedX = pos1.x() + t * (pos2.x() - pos1.x());
                                double interpolatedY = pos1.y() + t * (pos2.y() - pos1.y());
                                double interpolatedZ = pos1.z() + t * (pos2.z() - pos1.z());
                                for (int j = 0; j < 4; j++) {
                                    animatable.getCommandSenderWorld().addParticle(
                                            ParticleRegistry.NIGHTFALL_PARTICLE,
                                            interpolatedX,
                                            interpolatedY,
                                            interpolatedZ,
                                            (rand.nextDouble() - 0.5D) * 0.25f,
                                            (rand.nextDouble() - 0.5D) * 0.25f,
                                            (rand.nextDouble() - 0.5D) * 0.25f
                                    );
                                }
                            }
                        })
                );
            }
        }
        super.renderFinal(poseStack, animatable, model, bufferSource, buffer, partialTick, packedLight, packedOverlay, color);
    }
}
