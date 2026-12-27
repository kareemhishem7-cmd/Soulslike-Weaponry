package net.soulsweaponry.world.feature;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.soulsweaponry.SoulsWeaponry;

import java.util.List;

public class PlacedFeatures {

    public static final int VERGLAS_ORE_COUNT_PER_CHUNK = 50;
    public static final int VERGLAS_ORE_MIN_HEIGHT = -80;
    public static int VERGLAS_ORE_MAX_HEIGHT = 300;

    public static final int MOONSTONE_ORE_COUNT_PER_CHUNK = 4;
    public static final int MOONSTONE_ORE_MIN_HEIGHT = -80;
    public static final int MOONSTONE_ORE_MAX_HEIGHT = 16;

    public static final ResourceKey<PlacedFeature> MOONSTONE_ORE_PLACED_KEY = registerKey("moonstone_ore_placed");
    public static final ResourceKey<PlacedFeature> VERGLAS_ORE_PLACED_KEY = registerKey("verglas_ore_placed");

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        var featureLookup = context.lookup(Registries.CONFIGURED_FEATURE);

        register(context, MOONSTONE_ORE_PLACED_KEY, featureLookup.getOrThrow(ConfiguredFeatures.MOONSTONE_ORE_KEY), OrePlacement.modifiersWithCount(
                MOONSTONE_ORE_COUNT_PER_CHUNK,
                HeightRangePlacement.triangle(
                        VerticalAnchor.absolute(MOONSTONE_ORE_MIN_HEIGHT),
                        VerticalAnchor.absolute(MOONSTONE_ORE_MAX_HEIGHT)
                )));
        register(context, VERGLAS_ORE_PLACED_KEY, featureLookup.getOrThrow(ConfiguredFeatures.VERGLAS_ORE_KEY), OrePlacement.modifiersWithCount(
                VERGLAS_ORE_COUNT_PER_CHUNK,
                HeightRangePlacement.triangle(
                        VerticalAnchor.absolute(VERGLAS_ORE_MIN_HEIGHT),
                        VerticalAnchor.absolute(VERGLAS_ORE_MAX_HEIGHT)
                )));
    }

    public static ResourceKey<PlacedFeature> registerKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, name));
    }

    private static void register(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key, Holder<ConfiguredFeature<?, ?>> config, List<PlacementModifier> modifiers) {
        context.register(key, new PlacedFeature(config, List.copyOf(modifiers)));
    }
}
