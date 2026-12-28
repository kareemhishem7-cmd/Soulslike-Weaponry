package net.soulsweaponry.client.renderer.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.arrow.SilverArrow;

@Environment(EnvType.CLIENT)
public class SilverArrowRenderer extends ArrowRenderer<SilverArrow, ArrowRenderState> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/silver_arrow.png");

    public SilverArrowRenderer(Context context) {
        super(context);
    }

    @Override
    public ArrowRenderState createRenderState() {
        return new ArrowRenderState();
    }

    @Override
    protected Identifier getTextureLocation(ArrowRenderState state) {
        return TEXTURE;
    }
}