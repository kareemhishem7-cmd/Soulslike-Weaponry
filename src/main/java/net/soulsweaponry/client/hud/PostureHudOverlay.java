package net.soulsweaponry.client.hud;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.api.entitystats.EntityPosture;
import net.soulsweaponry.config.ClientConfig;
import net.soulsweaponry.entitydata.PostureData;

public class PostureHudOverlay extends EffectHudOverlay {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/gui/posture_bars.png");

    @Override
    public ResourceLocation getTexture(LocalPlayer player) {
        return TEXTURE;
    }

    @Override
    public int getBarPixelOffset(LocalPlayer player) {
        int posture = Math.max(0, PostureData.getPosture(player));
        int max = Math.max(1, EntityPosture.getMaxPostureLoss(player));
        posture = Math.min(posture, max);
        int pixels = posture * BAR_WIDTH / max;
        return Mth.clamp(pixels, 0, BAR_WIDTH);
    }

    @Override
    public boolean shouldShow(LocalPlayer player) {
        int posture = PostureData.getPosture(player);
        return posture > 0 && !ClientConfig.disable_player_posture_hud;
    }
}
