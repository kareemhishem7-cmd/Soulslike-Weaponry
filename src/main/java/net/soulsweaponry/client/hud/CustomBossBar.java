package net.soulsweaponry.client.hud;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

public record CustomBossBar(EntityType<?> entityType, ResourceLocation emptyBar, ResourceLocation filledBar) {

    public static final List<CustomBossBar> CUSTOM_BOSS_BARS = new ArrayList<>();

    public static void init() {
        // TODO this line is only for testing
        //CUSTOM_BOSS_BARS.add(new CustomBossBar(EntityRegistry.RETURNING_KNIGHT, new Identifier(SoulsWeaponry.ModId, "textures/gui/posture/empty.png"), new Identifier(SoulsWeaponry.ModId, "textures/gui/posture/full.png")));
    }
}