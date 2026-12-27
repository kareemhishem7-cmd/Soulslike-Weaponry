package net.soulsweaponry.client.hud;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.api.entitystats.EntityFrost;
import net.soulsweaponry.config.ClientConfig;
import net.soulsweaponry.entitydata.FrostData;

public class FrostHudOverlay extends EffectHudOverlay {

    private static final ResourceLocation NORMAL = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/gui/frost.png");
    private static final ResourceLocation COOLDOWN = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/gui/frost_cooldown.png");

    @Override
    public ResourceLocation getTexture(LocalPlayer player) {
        if (FrostData.isFrostCoolingDown(player)) {
            return COOLDOWN;
        }
        return NORMAL;
    }

    @Override
    public int getBarPixelOffset(LocalPlayer player) {
        int frost = Math.max(0, FrostData.getFrost(player));
        int max = Math.max(1, EntityFrost.getMaxFrostBuildup(player));
        frost = Math.min(frost, max);
        int pixels = frost * BAR_WIDTH / max;
        return Mth.clamp(pixels, 0, BAR_WIDTH);
    }

    @Override
    public boolean shouldShow(LocalPlayer player) {
        int frost = FrostData.getFrost(player);
        return frost > 0 && !ClientConfig.disable_player_frost_hud && !EntityFrost.isFrostBuildupDisabled(player);
    }
}
