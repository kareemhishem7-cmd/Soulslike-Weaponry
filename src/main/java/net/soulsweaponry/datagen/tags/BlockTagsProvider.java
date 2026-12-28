package net.soulsweaponry.datagen.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.soulsweaponry.registry.BlockRegistry;
import net.soulsweaponry.util.ModTags;

import java.util.concurrent.CompletableFuture;

public class BlockTagsProvider extends FabricTagsProvider.BlockTagsProvider {

    public BlockTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        //TODO when fabric adds remove from tag when using addTag (since we dont want everything in one tag),
        // add datagen instead of manual jsons regarding INCORRECT_FOR_X_TOOL

        this.tag(ModTags.Blocks.NEEDS_IRON_BLOCK_TOOL)
                .addOptionalTag(BlockTags.NEEDS_IRON_TOOL);
        this.tag(ModTags.Blocks.NEEDS_LOST_SOUL_TOOL)
                .addOptionalTag(BlockTags.NEEDS_IRON_TOOL);
        this.tag(ModTags.Blocks.NEEDS_LOST_SOUL_DURABLE_TOOL)
                .addOptionalTag(BlockTags.NEEDS_IRON_TOOL);
        this.tag(ModTags.Blocks.NEEDS_MOONSTONE_OR_VERGLAS_TOOL)
                .addOptionalTag(BlockTags.NEEDS_DIAMOND_TOOL);
        this.tag(ModTags.Blocks.NEEDS_CRIMSON_INGOT_TOOL)
                .addOptionalTag(BlockTags.NEEDS_DIAMOND_TOOL);
        this.tag(ModTags.Blocks.NEEDS_MOONSTONE_TOOL)
                .addOptionalTag(BlockTags.NEEDS_DIAMOND_TOOL);
        this.tag(ModTags.Blocks.NEEDS_ECHO_SHARD_TOOL)
                .addOptionalTag(BlockTags.NEEDS_DIAMOND_TOOL);

        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(BlockRegistry.MOONSTONE_ORE)
                .add(BlockRegistry.MOONSTONE_ORE_DEEPSLATE)
                .add(BlockRegistry.MOONSTONE_BLOCK)
                .add(BlockRegistry.CRACKED_INFUSED_BLACKSTONE)
                .add(BlockRegistry.INFUSED_BLACKSTONE)
                .add(BlockRegistry.CRIMSON_OBSIDIAN)
                .add(BlockRegistry.ALTAR_BLOCK)
                .add(BlockRegistry.BLACKSTONE_PEDESTAL)
                .add(BlockRegistry.VERGLAS_BLOCK)
                .add(BlockRegistry.VERGLAS_ORE)
                .add(BlockRegistry.VERGLAS_ORE_DEEPSLATE)
                .add(BlockRegistry.SOULFIRE_STAIN)
                .add(BlockRegistry.CHUNGUS_EMERALD_BLOCK)
                .add(BlockRegistry.CHUNGUS_MONOLITH);

        this.tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(BlockRegistry.WITHERED_DIRT)
                .add(BlockRegistry.WITHERED_GRASS_BLOCK);

        this.tag(BlockTags.DIRT)
                .add(BlockRegistry.WITHERED_DIRT)
                .add(BlockRegistry.WITHERED_GRASS_BLOCK);

        this.tag(BlockTags.NEEDS_DIAMOND_TOOL)
                .add(BlockRegistry.CRIMSON_OBSIDIAN)
                .add(BlockRegistry.ALTAR_BLOCK)
                .add(BlockRegistry.BLACKSTONE_PEDESTAL);

        this.tag(BlockTags.NEEDS_IRON_TOOL)
                .add(BlockRegistry.MOONSTONE_ORE)
                .add(BlockRegistry.MOONSTONE_ORE_DEEPSLATE)
                .add(BlockRegistry.MOONSTONE_BLOCK)
                .add(BlockRegistry.VERGLAS_ORE)
                .add(BlockRegistry.VERGLAS_ORE_DEEPSLATE)
                .add(BlockRegistry.VERGLAS_BLOCK)
                .add(BlockRegistry.CHUNGUS_EMERALD_BLOCK);

        this.tag(BlockTags.NEEDS_STONE_TOOL)
                .add(BlockRegistry.CRACKED_INFUSED_BLACKSTONE)
                .add(BlockRegistry.INFUSED_BLACKSTONE)
                .add(BlockRegistry.SOULFIRE_STAIN)
                .add(BlockRegistry.CHUNGUS_MONOLITH);
    }
}
