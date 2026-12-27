package net.soulsweaponry.datagen.loot_tables;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantment;
import net.soulsweaponry.registry.BlockRegistry;
import net.soulsweaponry.registry.ItemRegistry;

import java.util.concurrent.CompletableFuture;

public class BlockLootTableProvider extends FabricBlockLootTableProvider {

    public BlockLootTableProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {
        HolderLookup.RegistryLookup<Enchantment> impl = this.registries.lookupOrThrow(Registries.ENCHANTMENT);

        add(BlockRegistry.MOONSTONE_ORE, createOreDrop(BlockRegistry.MOONSTONE_ORE, ItemRegistry.MOONSTONE));
        add(BlockRegistry.MOONSTONE_ORE_DEEPSLATE, createOreDrop(BlockRegistry.MOONSTONE_ORE_DEEPSLATE, ItemRegistry.MOONSTONE));

        add(BlockRegistry.VERGLAS_ORE, createOreDrop(BlockRegistry.VERGLAS_ORE, ItemRegistry.VERGLAS));
        add(BlockRegistry.VERGLAS_ORE_DEEPSLATE, createOreDrop(BlockRegistry.VERGLAS_ORE_DEEPSLATE, ItemRegistry.VERGLAS));

        dropSelf(BlockRegistry.ALTAR_BLOCK);
        dropSelf(BlockRegistry.CHUNGUS_EMERALD_BLOCK);
        dropSelf(BlockRegistry.CHUNGUS_MONOLITH);
        dropSelf(BlockRegistry.CRACKED_INFUSED_BLACKSTONE);
        dropSelf(BlockRegistry.CRIMSON_OBSIDIAN);
        dropSelf(BlockRegistry.HYDRANGEA);
        dropSelf(BlockRegistry.INFUSED_BLACKSTONE);
        dropSelf(BlockRegistry.MOONSTONE_BLOCK);
        dropSelf(BlockRegistry.SOUL_LAMP);
        dropSelf(BlockRegistry.SOULFIRE_STAIN);
        dropSelf(BlockRegistry.VERGLAS_BLOCK);
        dropSelf(BlockRegistry.BLACKSTONE_PEDESTAL);

        dropSelf(BlockRegistry.WITHERED_DIRT);
        add(BlockRegistry.WITHERED_GRASS_BLOCK, createSingleItemTableWithSilkTouch(BlockRegistry.WITHERED_GRASS_BLOCK, BlockRegistry.WITHERED_DIRT));

        add(BlockRegistry.OLEANDER, createDoorTable(BlockRegistry.OLEANDER));
    }
}
