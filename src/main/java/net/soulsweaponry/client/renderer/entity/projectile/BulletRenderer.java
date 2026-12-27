package net.soulsweaponry.client.renderer.entity.projectile;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.entity.projectile.SilverBulletEntity;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.util.Color;

public abstract class BulletRenderer<T extends SilverBulletEntity> extends GeoProjectileRenderer<T> {

    public static final Color TRANSLUCENT_CYAN = Color.ofRGBA(0f, 1f, 1f, 0.5f);
    public static final Color TRANSLUCENT_WHITE = Color.ofRGBA(1f, 1f, 1f, 0.5f);

    public BulletRenderer(EntityRendererProvider.Context renderManager, GeoModel<T> model) {
        super(renderManager, model);
    }

    @Override
    public RenderType getRenderType(T animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }

    @Override
    public Color getRenderColor(T animatable, float partialTick, int packedLight) {
        if (animatable.isEchoCopy() && animatable.isNoPhysics()) {
            return TRANSLUCENT_CYAN;
        }
        if (animatable.isEchoCopy()) {
            return Color.CYAN;
        }
        if (animatable.isNoPhysics()) {
            return TRANSLUCENT_WHITE;
        }
        return super.getRenderColor(animatable, partialTick, packedLight);
    }
}
