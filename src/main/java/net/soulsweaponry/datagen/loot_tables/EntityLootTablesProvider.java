package net.soulsweaponry.datagen.loot_tables;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.ItemRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class EntityLootTablesProvider extends SimpleFabricLootTableProvider {

    public static final HashMap<String, ArrayList<Item>> BOSS_DROPS = new HashMap<>();

    private final HolderLookup.Provider registryLookup;

    public EntityLootTablesProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup, LootContextParamSets.ENTITY);
        this.registryLookup = registryLookup.join();
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> lootTableBiConsumer) {
        for (String id : BOSS_DROPS.keySet()) {
            LootTable.Builder builder = LootTable.lootTable();
            for (Item item : BOSS_DROPS.get(id)) {
                LootPool.Builder lootPoolBuilder = LootPool.lootPool().setRolls(ConstantValue.exactly(1));
                lootPoolBuilder.add(LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(ConstantValue.exactly(1))));
                builder.withPool(lootPoolBuilder);
            }
            ResourceLocation lootId = ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "entities/" + id);
            ResourceKey<LootTable> lootKey = ResourceKey.create(Registries.LOOT_TABLE, lootId);
            lootTableBiConsumer.accept(lootKey, builder);
        }

        registerEntityLootTable(lootTableBiConsumer, EntityRegistry.BIG_CHUNGUS, LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0f))
                        .setBonusRolls(ConstantValue.exactly(0.0f))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .add(
                                LootItem.lootTableItem(ItemRegistry.CHUNGUS_EMERALD)
                                        .apply(SetItemCountFunction.setCount(
                                                UniformGenerator.between(0.0f, 1.0f)
                                        ))
                                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                                                registryLookup,
                                                UniformGenerator.between(0.0f, 1.0f)
                                        ))
                        )
                ));

        registerEntityLootTable(lootTableBiConsumer, EntityRegistry.DARK_SORCERER, LootTable.lootTable()
                .withPool(
                        LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0f))
                                .setBonusRolls(ConstantValue.exactly(0.0f))
                                .when(LootItemKilledByPlayerCondition.killedByPlayer())
                                .add(
                                        LootItem.lootTableItem(ItemRegistry.LOST_SOUL)
                                                .apply(SetItemCountFunction.setCount(
                                                        UniformGenerator.between(0.0f, 1.0f))
                                                )
                                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                                                        registryLookup,
                                                        UniformGenerator.between(0.0f, 1.0f)
                                                ))
                                )
                )
        );

        registerEntityLootTable(lootTableBiConsumer, EntityRegistry.REMNANT, LootTable.lootTable()
                .withPool(
                        LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0f))
                                .setBonusRolls(ConstantValue.exactly(0.0f))
                                .when(LootItemKilledByPlayerCondition.killedByPlayer())
                                .add(
                                        LootItem.lootTableItem(ItemRegistry.SOUL_INGOT)
                                                .apply(SetItemCountFunction.setCount(
                                                        UniformGenerator.between(0.0f, 1.0f)
                                                ))
                                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                                                        registryLookup,
                                                        UniformGenerator.between(0.0f, 1.0f)
                                                ))
                                )
                )
        );

        registerEntityLootTable(lootTableBiConsumer, EntityRegistry.SOULMASS, LootTable.lootTable()
                .withPool(
                        LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0f))
                                .setBonusRolls(ConstantValue.exactly(0.0f))
                                .when(LootItemKilledByPlayerCondition.killedByPlayer())
                                .add(
                                        LootItem.lootTableItem(ItemRegistry.LOST_SOUL)
                                                .apply(SetItemCountFunction.setCount(
                                                        UniformGenerator.between(2f, 5f)
                                                ))
                                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                                                        registryLookup,
                                                        UniformGenerator.between(0.0f, 1.0f)
                                                ))
                                )
                )
        );

        registerEntityLootTable(lootTableBiConsumer, EntityRegistry.WARMTH_ENTITY, LootTable.lootTable()
                .withPool(
                        LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0f))
                                .setBonusRolls(ConstantValue.exactly(0.0f))
                                .when(LootItemKilledByPlayerCondition.killedByPlayer())
                                .add(
                                        LootItem.lootTableItem(Items.BLAZE_POWDER)
                                                .apply(SetItemCountFunction.setCount(
                                                        UniformGenerator.between(0.0f, 1.0f)
                                                ))
                                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                                                        registryLookup,
                                                        UniformGenerator.between(0.0f, 1.0f)
                                                ))
                                )
                )
        );

        registerEntityLootTable(lootTableBiConsumer, EntityRegistry.WITHERED_DEMON, LootTable.lootTable()
                .withPool(
                        LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0f))
                                .setBonusRolls(ConstantValue.exactly(0.0f))
                                .when(LootItemKilledByPlayerCondition.killedByPlayer())
                                .add(
                                        LootItem.lootTableItem(ItemRegistry.DEMON_HEART)
                                                .apply(SetItemCountFunction.setCount(
                                                        UniformGenerator.between(0.0f, 1.0f)
                                                ))
                                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                                                        registryLookup,
                                                        UniformGenerator.between(0.0f, 1.0f)
                                                ))
                                )
                )
        );

        registerEntityLootTable(lootTableBiConsumer, EntityRegistry.FROST_GIANT, LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1.0f, 3.0f))
                        .add(LootItem.lootTableItem(ItemRegistry.SOUL_INGOT))
                )
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1.0f, 4.0f))
                        .add(LootItem.lootTableItem(Items.ICE))
                )
        );

        registerEntityLootTable(lootTableBiConsumer, EntityRegistry.RIME_SPECTRE, LootTable.lootTable()
                .withPool(
                        LootPool.lootPool()
                                .setRolls(UniformGenerator.between(1.0f, 4.0f))
                                .add(LootItem.lootTableItem(Items.BLUE_ICE))
                )
        );
    }

    public static void registerEntityLootTable(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> lootTableBiConsumer, EntityType<?> entityType, LootTable.Builder lootTable) {
        ResourceLocation lootId = entityType.getDefaultLootTable().location();
        ResourceKey<LootTable> lootKey = ResourceKey.create(Registries.LOOT_TABLE, lootId);
        lootTableBiConsumer.accept(lootKey, lootTable);
    }
}
