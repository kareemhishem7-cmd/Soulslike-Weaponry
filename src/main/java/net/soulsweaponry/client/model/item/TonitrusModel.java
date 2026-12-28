package net.soulsweaponry.client.model.item;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.hammer.Tonitrus;
import net.soulsweaponry.registry.EffectRegistry;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class TonitrusModel extends GeoModel<Tonitrus> {

    private static final Identifier BASE  = Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/tonitrus.png");
    private static final Identifier GLOW  = Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/tonitrus_ani.png");

    @Override
    public Identifier getAnimationResource(Tonitrus animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/tonitrus.animation.json");
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/tonitrus.geo.json");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && player.hasEffect(EffectRegistry.STORMVEIL)) {
            return GLOW;
        }
        return BASE;
    }
}
