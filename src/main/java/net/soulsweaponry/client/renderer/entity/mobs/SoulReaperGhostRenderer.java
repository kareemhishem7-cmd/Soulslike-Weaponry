package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.SoulReaperGhostModel;
import net.soulsweaponry.client.registry.EntityModelLayerModRegistry;
import net.soulsweaponry.entity.mobs.SoulReaperGhost;
import org.jetbrains.annotations.Nullable;

public class SoulReaperGhostRenderer extends SoulReaperGhostParentRenderer<SoulReaperGhost, SoulReaperGhostModel<HumanoidRenderState>> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/soul_reaper_ghost.png");

    public SoulReaperGhostRenderer(Context context) {
        super(context,
                new SoulReaperGhostModel<>(context.bakeLayer(EntityModelLayerModRegistry.SOUL_REAPER_GHOST_LAYER)),
                new SoulReaperGhostModel<>(context.bakeLayer(EntityModelLayerModRegistry.SOUL_REAPER_GHOST_INNER_ARMOR)),
                new SoulReaperGhostModel<>(context.bakeLayer(EntityModelLayerModRegistry.SOUL_REAPER_GHOST_OUTER_ARMOR)));
    }

    @Override
    public Identifier getTextureLocation(HumanoidRenderState state) {
        return TEXTURE;
    }

    @Nullable
    @Override
    protected RenderType getRenderType(HumanoidRenderState state, boolean showBody, boolean translucent, boolean showOutline) {
        return super.getRenderType(state, showBody, true, showOutline);
    }
}
