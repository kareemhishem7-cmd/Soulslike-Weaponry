package net.soulsweaponry.util;

import com.geckolib.constant.dataticket.DataTicket;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.particles.ParticleHandler;
import org.joml.Matrix4f;

public class CustomDeathHandler {

    public static final DataTicket<Integer> DEATH_TICKS = DataTicket.create("soulsweapons_death_ticks", Integer.class);
    private static final float HALF_SQRT_3 = (float)(Math.sqrt(3.0) / 2.0);

    public static void deathExplosionEvent(Level world, Vec3 pos, SoundEvent sound, ParticleOptions... particles) {
        if (!world.isClientSide()) {
            ParticleHandler.particleSphereList(world, 1000, pos.x(), pos.y(), pos.z(), 1f, particles);
        }
        world.playSound(null, BlockPos.containing(pos), sound, SoundSource.HOSTILE, 1f, 1f);
    }

    public static void submitDeathLight(PoseStack stack, SubmitNodeCollector collector, double[] translation,
            int deathTicks, float partialTicks, int[] rgbColorOne, int[] rgbColorTwo, int[] rgbColorThree, int[] rgbColorFour) {
        if (deathTicks > 0) {
            float l = ((float)deathTicks + partialTicks) / 200.0f;
            float m = Math.min(l > 0.8f ? (l - 0.8f) / 0.2f : 0.0f, 1.0f);
            stack.pushPose();
            stack.translate(translation[0], translation[1], translation[2]);
            collector.submitCustomGeometry(stack, RenderTypes.lightning(), (pose, vertexConsumer4) -> {
                RandomSource random = RandomSource.create(432L);
                Matrix4f matrix4f = new Matrix4f(pose.pose());
                for (int n = 0; (float)n < (l + l * l) / 2.0F * 60.0F; ++n) {
                    matrix4f.rotate(Axis.XP.rotationDegrees(random.nextFloat() * 360.0f));
                    matrix4f.rotate(Axis.YP.rotationDegrees(random.nextFloat() * 360.0f));
                    matrix4f.rotate(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0f));
                    matrix4f.rotate(Axis.XP.rotationDegrees(random.nextFloat() * 360.0f));
                    matrix4f.rotate(Axis.YP.rotationDegrees(random.nextFloat() * 360.0f));
                    matrix4f.rotate(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0f + l * 90.0f));
                    float o = random.nextFloat() * 20.0f + 5.0f + m * 10.0f;
                    float p = random.nextFloat() * 2.0f + 1.0f + m * 2.0f;
                    int q = (int)(255.0f * (1.0f - m));
                    CustomDeathHandler.renderLight_1(vertexConsumer4, matrix4f, q, rgbColorOne);
                    CustomDeathHandler.renderLight_2(vertexConsumer4, matrix4f, o, p, rgbColorTwo);
                    CustomDeathHandler.renderLight_3(vertexConsumer4, matrix4f, o, p, rgbColorThree);
                    CustomDeathHandler.renderLight_1(vertexConsumer4, matrix4f, q, rgbColorOne);
                    CustomDeathHandler.renderLight_3(vertexConsumer4, matrix4f, o, p, rgbColorThree);
                    CustomDeathHandler.renderLight_4(vertexConsumer4, matrix4f, o, p, rgbColorFour);
                    CustomDeathHandler.renderLight_1(vertexConsumer4, matrix4f, q, rgbColorOne);
                    CustomDeathHandler.renderLight_4(vertexConsumer4, matrix4f, o, p, rgbColorFour);
                    CustomDeathHandler.renderLight_2(vertexConsumer4, matrix4f, o, p, rgbColorTwo);
                }
            });
            stack.popPose();
        }
    }

    private static void renderLight_1(VertexConsumer vertices, Matrix4f matrix, int alpha, int[] rgbColors) {
        vertices.addVertex(matrix, 0.0f, 0.0f, 0.0f).setColor(rgbColors[0], rgbColors[1], rgbColors[2], alpha);
    }

    private static void renderLight_2(VertexConsumer vertices, Matrix4f matrix, float y, float x, int[] rgbColors) {
        vertices.addVertex(matrix, -HALF_SQRT_3 * x, y, -0.5f * x).setColor(rgbColors[0], rgbColors[1], rgbColors[2], 0);
    }

    private static void renderLight_3(VertexConsumer vertices, Matrix4f matrix, float y, float x, int[] rgbColors) {
        vertices.addVertex(matrix, HALF_SQRT_3 * x, y, -0.5f * x).setColor(rgbColors[0], rgbColors[1], rgbColors[2], 0);
    }

    private static void renderLight_4(VertexConsumer vertices, Matrix4f matrix, float y, float z, int[] rgbColors) {
        vertices.addVertex(matrix, 0.0f, y, z).setColor(rgbColors[0], rgbColors[1], rgbColors[2], 0);
    }
}
