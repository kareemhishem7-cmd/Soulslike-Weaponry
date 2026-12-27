package net.soulsweaponry.client.model.item;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.items.hammer.Tonitrus;
import net.soulsweaponry.registry.EffectRegistry;
import software.bernie.geckolib.model.GeoModel;

public class TonitrusModel extends GeoModel<Tonitrus> {

    private static final ResourceLocation BASE  = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/tonitrus.png");
    private static final ResourceLocation GLOW  = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/item/tonitrus_ani.png");

    @Override
    public ResourceLocation getAnimationResource(Tonitrus animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/tonitrus.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(Tonitrus object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/tonitrus.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(Tonitrus object) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && player.hasEffect(EffectRegistry.STORMVEIL)) {
            return GLOW;
        }
        return BASE;
    }
}
