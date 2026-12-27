package net.soulsweaponry.datagen.loot_tables;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.registry.ItemRegistry;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class ChestLootTableProvider extends SimpleFabricLootTableProvider {

    private final HolderLookup.Provider registryLookup;

    public ChestLootTableProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup, LootContextParamSets.CHEST);
        this.registryLookup = registryLookup.join();
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> lootTableBiConsumer) {
        ResourceKey<LootTable> cathedralGoodLoot = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "chests/cathedral_good_loot"));
        LootPool.Builder pool = LootPool.lootPool()
                .setRolls(UniformGenerator.between(2.0f, 5.0f))
                .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(4)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 3.0f))))
                .add(LootItem.lootTableItem(Items.IRON_INGOT).setWeight(15)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 5.0f))))
                .add(LootItem.lootTableItem(Items.IRON_NUGGET).setWeight(25)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 5.0f))))
                .add(LootItem.lootTableItem(Items.GOLD_INGOT).setWeight(15)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0f, 7.0f))))
                .add(LootItem.lootTableItem(ItemRegistry.LOST_SOUL).setWeight(15)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 3.0f))))
                .add(LootItem.lootTableItem(Items.BONE).setWeight(25)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(4.0f, 6.0f))))
                .add(LootItem.lootTableItem(Items.CHAINMAIL_HELMET).setWeight(15))
                .add(LootItem.lootTableItem(Items.CHAINMAIL_CHESTPLATE).setWeight(10))
                .add(LootItem.lootTableItem(Items.CHAINMAIL_LEGGINGS).setWeight(10))
                .add(LootItem.lootTableItem(Items.CHAINMAIL_BOOTS).setWeight(15))
                .add(LootItem.lootTableItem(Items.BOOK).setWeight(20)
                        .apply(EnchantRandomlyFunction.randomApplicableEnchantment(this.registryLookup)))
                .add(LootItem.lootTableItem(Items.GOLDEN_APPLE).setWeight(15))
                .add(LootItem.lootTableItem(Items.ENCHANTED_GOLDEN_APPLE).setWeight(2));
        lootTableBiConsumer.accept(cathedralGoodLoot, LootTable.lootTable().withPool(pool));

        ResourceKey<LootTable> cathedralLoot = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "chests/cathedral_loot"));
        LootPool.Builder p1 = LootPool.lootPool()
                .setRolls(UniformGenerator.between(1.0f, 3.0f))
                .add(LootItem.lootTableItem(Items.GOLDEN_APPLE).setWeight(15))
                .add(LootItem.lootTableItem(Items.ENCHANTED_GOLDEN_APPLE).setWeight(1))
                .add(LootItem.lootTableItem(ItemRegistry.CHUNGUS_EMERALD).setWeight(15))
                .add(LootItem.lootTableItem(Items.MUSIC_DISC_STAL).setWeight(10))
                .add(LootItem.lootTableItem(Items.NAME_TAG).setWeight(20))
                .add(LootItem.lootTableItem(Items.IRON_CHESTPLATE).setWeight(10))
                .add(LootItem.lootTableItem(Items.IRON_HELMET).setWeight(15))
                .add(LootItem.lootTableItem(Items.IRON_LEGGINGS).setWeight(5))
                .add(LootItem.lootTableItem(Items.IRON_BOOTS).setWeight(5))
                .add(LootItem.lootTableItem(Items.BOOK).setWeight(10)
                        .apply(EnchantRandomlyFunction.randomApplicableEnchantment(this.registryLookup)));
        LootPool.Builder p2 = LootPool.lootPool()
                .setRolls(UniformGenerator.between(1.0f, 4.0f))
                .add(LootItem.lootTableItem(Items.IRON_INGOT).setWeight(10)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 4.0f))))
                .add(LootItem.lootTableItem(Items.GOLD_INGOT).setWeight(5)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 4.0f))))
                .add(LootItem.lootTableItem(Items.DEEPSLATE_TILES).setWeight(20))
                .add(LootItem.lootTableItem(ItemRegistry.LOST_SOUL).setWeight(20)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 4.0f))))
                .add(LootItem.lootTableItem(Items.COAL).setWeight(15)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 4.0f))))
                .add(LootItem.lootTableItem(Items.IRON_BLOCK).setWeight(4)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 2.0f))));
        LootPool.Builder p3 = LootPool.lootPool()
                .setRolls(ConstantValue.exactly(3.0f))
                .add(LootItem.lootTableItem(Items.BONE).setWeight(10)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 8.0f))))
                .add(LootItem.lootTableItem(Items.IRON_NUGGET).setWeight(15)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 7.0f))))
                .add(LootItem.lootTableItem(Items.STRING).setWeight(10)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 8.0f))));
        lootTableBiConsumer.accept(cathedralLoot, LootTable.lootTable().withPool(p1).withPool(p2).withPool(p3));
    }
}
