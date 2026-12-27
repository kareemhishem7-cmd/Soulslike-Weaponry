package net.soulsweaponry.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.render.*;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.TheEndPortalRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.registry.*;
import net.soulsweaponry.items.abilities.posthit.SwitchPostHit;
import net.soulsweaponry.networking.PacketReceiverRegistry;
import net.soulsweaponry.registry.BlockRegistry;
import net.soulsweaponry.registry.FluidRegistry;
import net.soulsweaponry.registry.WeaponRegistry;

import static net.minecraft.client.renderer.RenderStateShard.RENDERTYPE_END_PORTAL_SHADER;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;

public class SoulsWeaponryClient implements ClientModInitializer {

    public static final RenderType NIGHT_PROWLER_PORTAL = RenderType.create(
            "night_prowler_portal",
            DefaultVertexFormat.POSITION,
            VertexFormat.Mode.QUADS,
            256,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_END_PORTAL_SHADER)
                    .setTextureState(
                            RenderStateShard.MultiTextureStateShard.builder()
                                    // 2-3x .add(EndPortalBlockEntityRenderer.SKY_TEXTURE, false, false) alone gives blue-white-ish dimension looking like an orbital strike preparing, kinda cool
                                    //.add(EndPortalBlockEntityRenderer.SKY_TEXTURE, false, false)
                                    //.add(EndPortalBlockEntityRenderer.SKY_TEXTURE, false, false)
                                    .add(TheEndPortalRenderer.END_PORTAL_LOCATION, false, false)
                                    .add(TheEndPortalRenderer.END_PORTAL_LOCATION, false, false)
                                    .build()
                    )
                    .createCompositeState(false)
    );

    @Override
    public void onInitializeClient() {

        //Blocks
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlockRegistry.WITHERED_GRASS);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlockRegistry.WITHERED_TALL_GRASS);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlockRegistry.WITHERED_FERN);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlockRegistry.WITHERED_LARGE_FERN);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlockRegistry.WITHERED_BERRY_BUSH);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlockRegistry.HYDRANGEA);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlockRegistry.OLEANDER);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.translucent(), BlockRegistry.VERGLAS_BLOCK);
        BlockRenderLayerMap.INSTANCE.putFluids(RenderType.translucent(), FluidRegistry.STILL_PURIFIED_BLOOD, FluidRegistry.FLOWING_PURIFIED_BLOOD);

        EntityModelLayerModRegistry.initClient();
        EntityModelRegistry.initClient();
        PredicateRegistry.initClient();
        PacketReceiverRegistry.registerS2CReceivers();
        KeyBindRegistry.initClient();
        ParticleClientRegistry.initClient();
        HudRegistry.init();

        FluidRenderHandlerRegistry.INSTANCE.register(FluidRegistry.STILL_PURIFIED_BLOOD, FluidRegistry.FLOWING_PURIFIED_BLOOD,
                new SimpleFluidRenderHandler(
                        ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "block/purified_blood_still"),
                        ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "block/purified_blood_flow")
                ));

        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> {
            if (tintIndex > 0) {
                return FastColor.ARGB32.opaque(SwitchPostHit.getModelColor(stack));
            }
            return -1;
        }, WeaponRegistry.NIGHTLORDS_SWORD);
    }
}
