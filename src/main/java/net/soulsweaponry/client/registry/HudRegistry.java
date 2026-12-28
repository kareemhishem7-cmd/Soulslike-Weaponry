package net.soulsweaponry.client.registry;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.hud.*;

import java.util.Locale;

public class HudRegistry {

    public static int OVERLAY_Y_OFFSET = 0;

    public static void init() {
        registerEffectOverlay(new PostureHudOverlay());
        registerEffectOverlay(new BleedHudOverlay());
        registerEffectOverlay(new FrostHudOverlay());
        CustomBossBar.init();
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "target_posture_hud"),
                new TargetPostureHudOverlay()
        );
    }

    public static void registerEffectOverlay(EffectHudOverlay overlay) {
        overlay.setYOffset(OVERLAY_Y_OFFSET);
        String id = overlay.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, id),
                overlay
        );
        OVERLAY_Y_OFFSET += 30;
    }
}
