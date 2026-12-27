package net.soulsweaponry.world.feature;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.registry.BlockRegistry;

import java.util.List;

/**
 * Big thanks to KaupenJoe for showing how to do ore spawning through datagen.
 */
public class ConfiguredFeatures {

    public static final int MOONSTONE_ORE_VEIN_SIZE = 5;
    public static final int VERGLAS_ORE_VEIN_SIZE = 3;

    public static final ResourceKey<ConfiguredFeature<?, ?>> MOONSTONE_ORE_KEY = registerKey("moonstone_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> VERGLAS_ORE_KEY = registerKey("verglas_ore");

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        RuleTest stoneReplaceables = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslateReplaceables = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        // Nice to have these for later use even though they aren't being used
        RuleTest netherReplaceables = new TagMatchTest(BlockTags.BASE_STONE_NETHER);
        RuleTest endReplaceables = new BlockMatchTest(Blocks.END_STONE);

        List<OreConfiguration.TargetBlockState> overworldMoonstoneOres = List.of(
                OreConfiguration.target(stoneReplaceables, BlockRegistry.MOONSTONE_ORE.defaultBlockState()),
                OreConfiguration.target(deepslateReplaceables, BlockRegistry.MOONSTONE_ORE_DEEPSLATE.defaultBlockState())
        );
        List<OreConfiguration.TargetBlockState> overworldVerglasOres = List.of(
                OreConfiguration.target(stoneReplaceables, BlockRegistry.VERGLAS_ORE.defaultBlockState()),
                OreConfiguration.target(deepslateReplaceables, BlockRegistry.VERGLAS_ORE_DEEPSLATE.defaultBlockState())
        );

        register(context, MOONSTONE_ORE_KEY, Feature.ORE, new OreConfiguration(overworldMoonstoneOres, MOONSTONE_ORE_VEIN_SIZE, 0.75f));
        register(context, VERGLAS_ORE_KEY, Feature.ORE, new OreConfiguration(overworldVerglasOres, VERGLAS_ORE_VEIN_SIZE, 0.75f));
    }

    public static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, name));
    }

    private static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(BootstrapContext<ConfiguredFeature<?, ?>> context, ResourceKey<ConfiguredFeature<?, ?>> key, F feature, FC configuration) {
        context.register(key, new ConfiguredFeature<>(feature, configuration));
    }
}
