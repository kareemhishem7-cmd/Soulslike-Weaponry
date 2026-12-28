package net.soulsweaponry.client.renderer.entity.mobs;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.MoonknightModel;
import net.soulsweaponry.entity.mobs.Moonknight;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.util.CustomDeathHandler;

public class MoonknightRenderer extends GeoEntityRenderer<Moonknight, EntityRenderState> {

    private static final DataTicket<Float> HEAD_PITCH = DataTicket.create("soulsweapons_mk_head_pitch", Float.class);
    private static final DataTicket<Float> HEAD_YAW = DataTicket.create("soulsweapons_mk_head_yaw", Float.class);
    private static final DataTicket<Boolean> HAS_BEAM = DataTicket.create("soulsweapons_mk_has_beam", Boolean.class);
    private static final DataTicket<Vec3> BEAM_OFFSET = DataTicket.create("soulsweapons_mk_beam_off", Vec3.class);
    private static final DataTicket<Integer> TICK_COUNT = DataTicket.create("soulsweapons_mk_ticks", Integer.class);
    private static final DataTicket<Boolean> CHARGING_PARTICLES = DataTicket.create("soulsweapons_mk_charge", Boolean.class);

    int[] rgbColorOne = {254, 200, 203};
    int[] rgbColorTwo = {254, 254, 218};
    int[] rgbColorThree = {106, 73, 156};
    int[] rgbColorFour = {176, 253, 252};
    double[] translation = {0, 4, 0};
    public static final Identifier CRYSTAL_BEAM_TEXTURE = Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/core_beam.png");
    private static final RenderType CRYSTAL_BEAM_LAYER = RenderTypes.endCrystalBeam(CRYSTAL_BEAM_TEXTURE);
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
    public void addRenderData(Moonknight entity, Void relatedObject, EntityRenderState renderState, float partialTick) {
        super.addRenderData(entity, relatedObject, renderState, partialTick);
        renderState.addGeckolibData(CustomDeathHandler.DEATH_TICKS, entity.deathTicks);
        renderState.addGeckolibData(TICK_COUNT, entity.tickCount);

        float bodyYaw = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
        float headYaw = Mth.rotLerp(partialTick, entity.yHeadRotO, entity.yHeadRot);
        renderState.addGeckolibData(HEAD_YAW, -Mth.wrapDegrees(headYaw - bodyYaw));
        renderState.addGeckolibData(HEAD_PITCH, -Mth.lerp(partialTick, entity.xRotO, entity.getXRot()));

        BlockPos blockPos = entity.getBeamLocation();
        boolean hasBeam = entity.getCanBeam() && blockPos != null && !entity.isDeadOrDying();
        renderState.addGeckolibData(HAS_BEAM, hasBeam);
        if (hasBeam) {
            float exactTarget = Mth.lerp(partialTick, entity.prevBeamHeight, entity.getBeamHeight());
            if (exactTarget < entity.renderBeamHeight) {
                entity.renderBeamHeight = exactTarget;
            }
            entity.renderBeamHeight += (exactTarget - entity.renderBeamHeight) * 0.1f;
            double p = (double) blockPos.getX() + 0.5 - entity.getX();
            double q = (double) blockPos.getY() + entity.renderBeamHeight - entity.getY();
            double r = (double) blockPos.getZ() + 0.5 - entity.getZ();
            renderState.addGeckolibData(BEAM_OFFSET, new Vec3(p, q, r));
        }

        boolean spawnParticles = entity.isPhaseTwo() && !entity.isDeadOrDying() && entity.isSwordCharging();
        renderState.addGeckolibData(CHARGING_PARTICLES, spawnParticles);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<EntityRenderState> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);
        snapshots.ifPresent("head", head -> {
            float pitch = renderPassInfo.getOrDefaultGeckolibData(HEAD_PITCH, 0f);
            float yaw = renderPassInfo.getOrDefaultGeckolibData(HEAD_YAW, 0f);
            head.setRotX(pitch * Mth.DEG_TO_RAD);
            head.setRotY(yaw * Mth.DEG_TO_RAD);
        });
    }

    @Override
    public void preRenderPass(RenderPassInfo<EntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
        super.preRenderPass(renderPassInfo, renderTasks);
        if (renderPassInfo.getOrDefaultGeckolibData(CHARGING_PARTICLES, false)) {
            int ticks = renderPassInfo.getOrDefaultGeckolibData(TICK_COUNT, -1);
            if (this.currentTick < 0 || this.currentTick != ticks) {
                this.currentTick = ticks;
                Vec3[] positions = new Vec3[2];
                Runnable trySpawn = () -> {
                    if (positions[0] != null && positions[1] != null && Minecraft.getInstance().level != null) {
                        Vec3 pos1 = positions[0];
                        Vec3 pos2 = positions[1];
                        RandomSource rand = Minecraft.getInstance().level.getRandom();
                        int segments = 8;
                        for (int i = 0; i <= segments; i++) {
                            double t = i / (double) segments;
                            double ix = pos1.x + t * (pos2.x - pos1.x);
                            double iy = pos1.y + t * (pos2.y - pos1.y);
                            double iz = pos1.z + t * (pos2.z - pos1.z);
                            for (int j = 0; j < 4; j++) {
                                Minecraft.getInstance().level.addParticle(
                                        ParticleRegistry.NIGHTFALL_PARTICLE,
                                        ix, iy, iz,
                                        (rand.nextDouble() - 0.5D) * 0.25f,
                                        (rand.nextDouble() - 0.5D) * 0.25f,
                                        (rand.nextDouble() - 0.5D) * 0.25f
                                );
                            }
                        }
                    }
                };
                renderPassInfo.addBonePositionListener("particle1", (worldPos, localPos, modelPos) -> {
                    positions[0] = worldPos;
                    trySpawn.run();
                });
                renderPassInfo.addBonePositionListener("particle2", (worldPos, localPos, modelPos) -> {
                    positions[1] = worldPos;
                    trySpawn.run();
                });
            }
        }
    }

    @Override
    public void submit(EntityRenderState renderState, PoseStack stack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        super.submit(renderState, stack, collector, cameraState);
        float partialTicks = renderState.getPartialTick();
        int deathTicks = renderState.getOrDefaultGeckolibData(CustomDeathHandler.DEATH_TICKS, 0);
        CustomDeathHandler.submitDeathLight(stack, collector, this.translation, deathTicks, partialTicks,
                this.rgbColorOne, this.rgbColorTwo, this.rgbColorThree, this.rgbColorFour);

        if (renderState.getOrDefaultGeckolibData(HAS_BEAM, false)) {
            Vec3 off = renderState.getGeckolibData(BEAM_OFFSET);
            if (off != null) {
                float yOffset = 6f;
                int age = renderState.getOrDefaultGeckolibData(TICK_COUNT, 0);
                stack.pushPose();
                stack.translate((float) off.x, (float) off.y, (float) off.z);
                submitCoreBeam((float) -off.x, (float) -off.y + yOffset, (float) -off.z, partialTicks, age, stack, collector);
                stack.popPose();
            }
        }
    }

    private void submitCoreBeam(float dx, float dy, float dz, float tickDelta, int age, PoseStack matrices, SubmitNodeCollector collector) {
        submitBeamRing(dx, dy, dz, tickDelta, age, matrices, collector, 1.0f, 255, 255, 255, 255);
        submitBeamRing(dx, dy, dz, tickDelta, age, matrices, collector, 0.8f, 200, 200, 255, 200);
        submitBeamRing(dx, dy, dz, tickDelta, age, matrices, collector, 0.4f, 255, 255, 255, 128);
    }

    private static void submitBeamRing(float dx, float dy, float dz, float tickDelta, int age, PoseStack matrices, SubmitNodeCollector collector, float radiusScale, int r, int g, int b, int a) {
        float xzLen = Mth.sqrt(dx * dx + dz * dz);
        float vecLen = Mth.sqrt(dx * dx + dy * dy + dz * dz);

        matrices.pushPose();
        matrices.mulPose(Axis.YP.rotation((float) (-Math.atan2(dz, dx)) - 1.5707964f));
        matrices.mulPose(Axis.XP.rotation((float) (-Math.atan2(xzLen, dy)) - 1.5707964f));

        float vMin = 0.0f - ((age + tickDelta) * -0.05f);
        float vMax = vecLen / 32.0f - ((age + tickDelta) * -0.05f);
        collector.submitCustomGeometry(matrices, CRYSTAL_BEAM_LAYER, (pose, vb) -> {
            float prevX = 0, prevY = 0, prevU = 0;
            for (int i = 1; i <= 8; i++) {
                float theta = i * (Mth.PI * 2F) / 8F;
                float cx = Mth.sin(theta) * 0.75f * radiusScale;
                float cy = Mth.cos(theta) * 0.75f * radiusScale;
                float u = (float) i / 8F;
                vb.addVertex(pose.pose(), prevX * radiusScale, prevY * radiusScale, 0)
                        .setColor(r, g, b, a).setUv(prevU, vMin).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULLBRIGHT_LIGHT)
                        .setNormal(pose, 0, -1, 0);
                vb.addVertex(pose.pose(), prevX, prevY, vecLen)
                        .setColor(r, g, b, a).setUv(prevU, vMax).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULLBRIGHT_LIGHT)
                        .setNormal(pose, 0, -1, 0);
                vb.addVertex(pose.pose(), cx, cy, vecLen)
                        .setColor(r, g, b, a).setUv(u, vMax).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULLBRIGHT_LIGHT)
                        .setNormal(pose, 0, -1, 0);
                vb.addVertex(pose.pose(), cx * radiusScale, cy * radiusScale, 0)
                        .setColor(r, g, b, a).setUv(u, vMin).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULLBRIGHT_LIGHT)
                        .setNormal(pose, 0, -1, 0);
                prevX = cx;
                prevY = cy;
                prevU = u;
            }
        });
        matrices.popPose();
    }
}
