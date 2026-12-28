package net.soulsweaponry.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.registry.*;
import net.soulsweaponry.networking.PacketReceiverRegistry;
import net.soulsweaponry.registry.FluidRegistry;

public class SoulsWeaponryClient implements ClientModInitializer {

    public static final RenderType NIGHT_PROWLER_PORTAL = RenderTypes.endPortal();

    @Override
    public void onInitializeClient() {
        EntityModelLayerModRegistry.initClient();
        EntityModelRegistry.initClient();
        PredicateRegistry.initClient();
        PacketReceiverRegistry.registerS2CReceivers();
        KeyBindRegistry.initClient();
        ParticleClientRegistry.initClient();
        HudRegistry.init();

        FluidRenderingRegistry.register(
                FluidRegistry.STILL_PURIFIED_BLOOD,
                FluidRegistry.FLOWING_PURIFIED_BLOOD,
                new FluidModel.Unbaked(
                        new Material(Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "block/purified_blood_still"), true),
                        new Material(Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "block/purified_blood_flow"), true),
                        null,
                        null
                )
        );
    }
}
