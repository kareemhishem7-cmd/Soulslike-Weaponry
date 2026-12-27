package net.soulsweaponry.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.config.ClientConfig;
import net.soulsweaponry.entitydata.TargetPostureData;
import net.soulsweaponry.mixin.BossBarHudAccessor;

import java.util.Map;
import java.util.UUID;

public class TargetPostureHudOverlay implements HudRenderCallback {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/gui/posture_bars_target.png");

    @Override
    public void onHudRender(GuiGraphics drawContext, DeltaTracker renderTickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client != null && !ClientConfig.disable_target_posture_hud) {
            int width = client.getWindow().getGuiScaledWidth();
            int height = client.getWindow().getGuiScaledHeight();
            int barX = width / 2 - 91;
            if (client.player != null && !client.player.isDeadOrDying()) {
                int posture = TargetPostureData.getTargetPosture(client.player);
                float posturePerPixel = TargetPostureData.getTargetsMaxPosture(client.player) / (float) 182;
                int pixelOffset = Mth.floor((float) posture / posturePerPixel);
                if (posture > 0) {
                    RenderSystem.setShader(GameRenderer::getPositionTexShader);
                    RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

                    BossHealthOverlay bossHud = Minecraft.getInstance().gui.getBossOverlay();
                    Map<UUID, LerpingBossEvent> bars = ((BossBarHudAccessor)bossHud).getBossBars();
                    String name = TargetPostureData.getTargetName(client.player);
                    int initialBarY = 12;
                    final int SLOT_HEIGHT = 19;
                    int maxY = height / 3;
                    int available = maxY - initialBarY;
                    int slotCount = Math.min(bars.size(), (available + SLOT_HEIGHT) / SLOT_HEIGHT);
                    int barY = initialBarY + slotCount * SLOT_HEIGHT;
                    Font font = client.font;
                    int nameWidth = font.width(name);
                    int textX = barX + (182 - nameWidth) / 2; // Centered
                    int textY = barY - 9;
                    drawContext.drawString(font, name, textX, textY, 0xFFFFFF);

                    drawContext.blit(TEXTURE, barX - 25, barY - 10, 0, 0, 25, 25, 207 ,25); // Icon
                    drawContext.blit(TEXTURE, barX, barY, 25, 10, 182, 5, 207, 25); // Empty
                    drawContext.blit(TEXTURE, barX, barY, 25, 15, pixelOffset, 5, 207, 25); // Filled
                }
            }
        }
    }
}
