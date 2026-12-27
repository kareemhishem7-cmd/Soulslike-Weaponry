package net.soulsweaponry.client.renderer.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.entity.projectile.arrow.TrueDamageArrow;

@Environment(EnvType.CLIENT)
public class KrakenSlayerProjectileRenderer extends ArrowRenderer<TrueDamageArrow> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("soulsweapons", "textures/entity/kraken_slayer_projectile.png");

    public KrakenSlayerProjectileRenderer(Context context) {
        super(context);
    }

    public ResourceLocation getTexture(TrueDamageArrow entity) {
        return TEXTURE;
    }
}
