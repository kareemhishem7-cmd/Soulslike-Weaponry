package net.soulsweaponry.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.Identifier;

public abstract class EffectHudOverlay implements HudElement {

    private int yOffset = 0;
    public static final int BAR_WIDTH = 182;
    public static final int BAR_HEIGHT = 5;

    @Override
    public void extractRenderState(GuiGraphicsExtractor drawContext, DeltaTracker renderTickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client != null) {
            int width = client.getWindow().getGuiScaledWidth();
            int height = client.getWindow().getGuiScaledHeight();
            int x = width / 2;
            int y = height;
            int barY = y / 2 + 10 - this.yOffset;
            int barX = x / 10;
            if (client.player != null && !client.player.isDeadOrDying()) {
                int pixelOffset = this.getBarPixelOffset(client.player);
                if (this.shouldShow(client.player)) {
                    RenderSystem.setShader(GameRenderer::getPositionTexShader);
                    RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
                    drawContext.blit(this.getTexture(client.player), barX - 25, barY - 10, 0, 0, 25, 25, 207 ,25); // Icon
                    drawContext.blit(this.getTexture(client.player), barX, barY, 25, 10, BAR_WIDTH, BAR_HEIGHT, 207, 25); // Empty
                    drawContext.blit(this.getTexture(client.player), barX, barY, 25, 15, pixelOffset, BAR_HEIGHT, 207, 25); // Filled
                }
            }
        }
    }

    public abstract Identifier getTexture(LocalPlayer player);
    public abstract int getBarPixelOffset(LocalPlayer player);
    public abstract boolean shouldShow(LocalPlayer player);

    public void setYOffset(int yOffset) {
        this.yOffset = yOffset;
    }
}
