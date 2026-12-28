package net.soulsweaponry.client.renderer.entity.projectile;

import com.geckolib.model.GeoModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.soulsweaponry.entity.projectile.SilverBulletEntity;

public abstract class BulletRenderer<T extends SilverBulletEntity> extends GeoProjectileRenderer<T> {

    public static final int TRANSLUCENT_CYAN = ARGB.color(128, 0, 255, 255);
    public static final int CYAN = ARGB.color(255, 0, 255, 255);
    public static final int TRANSLUCENT_WHITE = ARGB.color(128, 255, 255, 255);

    public BulletRenderer(EntityRendererProvider.Context renderManager, GeoModel<T> model) {
        super(renderManager, model);
    }

    @Override
    public RenderType getRenderType(EntityRenderState renderState, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }

    @Override
    public int getRenderColor(T animatable, Void relatedObject, float partialTick) {
        if (animatable.isEchoCopy() && animatable.isNoPhysics()) {
            return TRANSLUCENT_CYAN;
        }
        if (animatable.isEchoCopy()) {
            return CYAN;
        }
        if (animatable.isNoPhysics()) {
            return TRANSLUCENT_WHITE;
        }
        return super.getRenderColor(animatable, relatedObject, partialTick);
    }
}
