package net.soulsweaponry.client.renderer.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.arrow.SilverArrow;

@Environment(EnvType.CLIENT)
public class SilverArrowRenderer extends ArrowRenderer<SilverArrow> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/silver_arrow.png");

    public SilverArrowRenderer(Context context) {
        super(context);
    }

    public ResourceLocation getTexture(SilverArrow entity) {
        return TEXTURE;
    }
}