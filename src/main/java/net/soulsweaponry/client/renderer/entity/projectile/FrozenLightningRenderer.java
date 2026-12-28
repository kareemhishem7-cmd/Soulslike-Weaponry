package net.soulsweaponry.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.RandomSource;
import net.soulsweaponry.entity.projectile.noclip.FrozenLightning;
import org.joml.Matrix4f;

public class FrozenLightningRenderer extends EntityRenderer<FrozenLightning, FrozenLightningRenderer.State> {

    public static class State extends EntityRenderState {
        public long[] seeds = new long[0];
    }

    public FrozenLightningRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FrozenLightning entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.seeds = entity.seeds != null ? entity.seeds.clone() : new long[0];
    }

    @Override
    public void submit(State state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState cameraState) {
        super.submit(state, matrices, collector, cameraState);
        if (state.seeds.length == 0) {
            return;
        }
        collector.submitCustomGeometry(matrices, RenderTypes.lightning(), (pose, vertexConsumer) -> {
            Matrix4f positionMatrix = pose.pose();
            for (long seed : state.seeds) {
                float[] xCoords = new float[8];
                float[] zCoords = new float[8];
                float currentX = 0.0F;
                float currentZ = 0.0F;

                RandomSource random = RandomSource.create(seed);
                for (int segmentIndex = 7; segmentIndex >= 0; segmentIndex--) {
                    xCoords[segmentIndex] = currentX;
                    zCoords[segmentIndex] = currentZ;
                    currentX += (float) (random.nextInt(11) - 5);
                    currentZ += (float) (random.nextInt(11) - 5);
                }
                for (int layer = 0; layer < 4; layer++) {
                    RandomSource layerRandom = RandomSource.create(seed);
                    float red = layer >= 2 ? 0.2F : 0.45F;
                    float green = layer >= 2 ? 0.45F : 0.92F;
                    float blue = layer >= 2 ? 0.5F : 1.0F;
                    for (int branchDepth = 0; branchDepth < 3; branchDepth++) {
                        int startSegment = 7;
                        int endSegment = 0;
                        if (branchDepth > 0) {
                            startSegment = 7 - branchDepth;
                            endSegment = startSegment - 2;
                        }
                        float prevXOffset = xCoords[startSegment] - currentX;
                        float prevZOffset = zCoords[startSegment] - currentZ;

                        for (int segment = startSegment; segment >= endSegment; segment--) {
                            float currentXOffset = prevXOffset;
                            float currentZOffset = prevZOffset;
                            if (branchDepth == 0) {
                                prevXOffset += (float) (layerRandom.nextInt(11) - 5);
                                prevZOffset += (float) (layerRandom.nextInt(11) - 5);
                            } else {
                                prevXOffset += (float) (layerRandom.nextInt(31) - 15);
                                prevZOffset += (float) (layerRandom.nextInt(31) - 15);
                            }
                            float thicknessStart = 0.1F + (float) layer * 0.2F;
                            if (branchDepth == 0) {
                                thicknessStart *= (float) segment * 0.1F + 1.0F;
                            }
                            float thicknessEnd = 0.1F + (float) layer * 0.2F;
                            if (branchDepth == 0) {
                                thicknessEnd *= ((float) segment - 1.0F) * 0.1F + 1.0F;
                            }

                            drawBranch(positionMatrix, vertexConsumer, prevXOffset, prevZOffset, segment, currentXOffset, currentZOffset,
                                    red, green, blue, thicknessStart, thicknessEnd, false, false, true, false);
                            drawBranch(positionMatrix, vertexConsumer, prevXOffset, prevZOffset, segment, currentXOffset, currentZOffset,
                                    red, green, blue, thicknessStart, thicknessEnd, true, false, true, true);
                            drawBranch(positionMatrix, vertexConsumer, prevXOffset, prevZOffset, segment, currentXOffset, currentZOffset,
                                    red, green, blue, thicknessStart, thicknessEnd, true, true, false, true);
                            drawBranch(positionMatrix, vertexConsumer, prevXOffset, prevZOffset, segment, currentXOffset, currentZOffset,
                                    red, green, blue, thicknessStart, thicknessEnd, false, true, false, false);
                        }
                    }
                }
            }
        });
    }

    private static void drawBranch(
            Matrix4f matrix, VertexConsumer buffer,
            float x1, float z1, int y, float x2, float z2,
            float red, float green, float blue, float offset2, float offset1,
            boolean shiftEast1, boolean shiftSouth1, boolean shiftEast2, boolean shiftSouth2
    ) {
        buffer.addVertex(matrix, x1 + (shiftEast1 ? offset1 : -offset1), (float)(y * 16), z1 + (shiftSouth1 ? offset1 : -offset1)).setColor(red, green, blue, 0.3F);
        buffer.addVertex(matrix, x2 + (shiftEast1 ? offset2 : -offset2), (float)((y + 1) * 16), z2 + (shiftSouth1 ? offset2 : -offset2)).setColor(red, green, blue, 0.3F);
        buffer.addVertex(matrix, x2 + (shiftEast2 ? offset2 : -offset2), (float)((y + 1) * 16), z2 + (shiftSouth2 ? offset2 : -offset2)).setColor(red, green, blue, 0.3F);
        buffer.addVertex(matrix, x1 + (shiftEast2 ? offset1 : -offset1), (float)(y * 16), z1 + (shiftSouth2 ? offset1 : -offset1)).setColor(red, green, blue, 0.3F);
    }
}
