package net.soulsweaponry.client.renderer.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.entity.projectile.arrow.ChargedArrow;

@Environment(EnvType.CLIENT)
public class ChargedArrowRenderer extends ArrowRenderer<ChargedArrow> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("soulsweapons", "textures/entity/charged_arrow.png");

    public ChargedArrowRenderer(Context context) {
        super(context);
    }

    public ResourceLocation getTexture(ChargedArrow entity) {
        return TEXTURE;
    }
   
}
