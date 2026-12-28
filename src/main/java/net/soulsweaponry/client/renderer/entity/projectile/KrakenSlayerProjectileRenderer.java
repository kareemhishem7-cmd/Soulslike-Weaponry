package net.soulsweaponry.client.renderer.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.entity.projectile.arrow.TrueDamageArrow;

@Environment(EnvType.CLIENT)
public class KrakenSlayerProjectileRenderer extends ArrowRenderer<TrueDamageArrow, ArrowRenderState> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("soulsweapons", "textures/entity/kraken_slayer_projectile.png");

    public KrakenSlayerProjectileRenderer(Context context) {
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
