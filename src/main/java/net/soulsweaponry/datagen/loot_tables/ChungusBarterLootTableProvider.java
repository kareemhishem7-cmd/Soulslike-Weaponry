package net.soulsweaponry.datagen.loot_tables;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetEnchantmentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SetPotionFunction;
import net.minecraft.world.level.storage.loot.functions.SetStewEffectFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.registry.BlockRegistry;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.ItemRegistry;
import net.soulsweaponry.registry.WeaponRegistry;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class ChungusBarterLootTableProvider extends SimpleFabricLootTableSubProvider {

    private final HolderLookup.Provider registryLookup;

    public ChungusBarterLootTableProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup, LootContextParamSets.PIGLIN_BARTER);
        this.registryLookup = registryLookup.join();
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> lootTableBiConsumer) {
        HolderLookup.RegistryLookup<Enchantment> impl = this.registryLookup.lookupOrThrow(Registries.ENCHANTMENT);

        ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "gameplay/chungus_bartering"));
        LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1));

        // troll drops
        pool.add(LootItem.lootTableItem(Items.CARVED_PUMPKIN).setWeight(70)
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.BINDING_CURSE), ConstantValue.exactly(1))));
        pool.add(LootItem.lootTableItem(Items.BOOK).setWeight(50)
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.VANISHING_CURSE), ConstantValue.exactly(1))));
        pool.add(LootItem.lootTableItem(Items.BOOK).setWeight(50)
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.BINDING_CURSE), ConstantValue.exactly(1))));
        pool.add(LootItem.lootTableItem(Items.SPONGE).setWeight(60)
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.SWIFT_SNEAK), UniformGenerator.between(1.0F, 10f)))
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.SOUL_SPEED), UniformGenerator.between(1.0F, 10f)))
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.UNBREAKING), UniformGenerator.between(1.0F, 10f))));
        pool.add(LootItem.lootTableItem(Items.INFESTED_DEEPSLATE).setWeight(90).apply(SetItemCountFunction.setCount(UniformGenerator.between(5, 32))));
        pool.add(LootItem.lootTableItem(Items.INFESTED_COBBLESTONE).setWeight(90).apply(SetItemCountFunction.setCount(UniformGenerator.between(5, 32))));
        pool.add(LootItem.lootTableItem(Items.INFESTED_STONE).setWeight(90).apply(SetItemCountFunction.setCount(UniformGenerator.between(5, 32))));
        pool.add(LootItem.lootTableItem(Items.GOLDEN_HOE).setWeight(80)
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.LOYALTY), ConstantValue.exactly(3))));
        pool.add(LootItem.lootTableItem(Items.SHIELD).setWeight(80)
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.SHARPNESS), ConstantValue.exactly(5))));
        pool.add(LootItem.lootTableItem(Items.CHAINMAIL_BOOTS).setWeight(50)
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.AQUA_AFFINITY), UniformGenerator.between(1.0F, 10f))));
        pool.add(LootItem.lootTableItem(Items.ENDERMITE_SPAWN_EGG).setWeight(30).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 64))));
        pool.add(LootItem.lootTableItem(Items.LEATHER_HORSE_ARMOR).setWeight(30).apply(SetItemCountFunction.setCount(ConstantValue.exactly(32))));
        pool.add(it(Items.RABBIT_SPAWN_EGG, 25));
        pool.add(LootItem.lootTableItem(Items.REINFORCED_DEEPSLATE).setWeight(8).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 8))));
        pool.add(LootItem.lootTableItem(Items.END_ROD).setWeight(40)
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 4)))
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.PROTECTION), UniformGenerator.between(1.0F, 10f))));
        pool.add(LootItem.lootTableItem(Items.CAKE).setWeight(50).apply(SetItemCountFunction.setCount(ConstantValue.exactly(16))));
        pool.add(LootItem.lootTableItem(Items.FLINT_AND_STEEL).setWeight(40)
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.FIRE_ASPECT), UniformGenerator.between(5.0F, 10f))));
        pool.add(LootItem.lootTableItem(Items.POISONOUS_POTATO).setWeight(80)
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.BANE_OF_ARTHROPODS), UniformGenerator.between(3.0F, 10f))));
        pool.add(LootItem.lootTableItem(Items.SUSPICIOUS_STEW).setWeight(80).apply(SetStewEffectFunction.stewEffect()
                        .withEffect(MobEffects.BAD_OMEN, ConstantValue.exactly(6969))
                        .withEffect(MobEffects.MINING_FATIGUE, ConstantValue.exactly(6969))));

        // mid drops
        pool.add(LootItem.lootTableItem(Items.IRON_NUGGET).setWeight(100).apply(SetItemCountFunction.setCount(UniformGenerator.between(10, 36))));
        pool.add(LootItem.lootTableItem(Items.LEATHER).setWeight(100).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))));
        pool.add(LootItem.lootTableItem(Items.STRING).setWeight(100).apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 9))));
        pool.add(LootItem.lootTableItem(Items.WHEAT_SEEDS).setWeight(120).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 8))));
        pool.add(it(Items.BAMBOO, 100));
        pool.add(LootItem.lootTableItem(Items.POTION).setWeight(70).apply(SetPotionFunction.setPotion(Potions.HARMING)));
        pool.add(LootItem.lootTableItem(Items.POTION).setWeight(70).apply(SetPotionFunction.setPotion(Potions.WATER)));
        pool.add(it(Items.BUCKET, 80));
        pool.add(LootItem.lootTableItem(Items.YELLOW_DYE).setWeight(100).apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 19))));
        pool.add(LootItem.lootTableItem(Items.RED_DYE).setWeight(100).apply(SetItemCountFunction.setCount(UniformGenerator.between(5, 14))));
        pool.add(LootItem.lootTableItem(Items.WHITE_DYE).setWeight(100).apply(SetItemCountFunction.setCount(UniformGenerator.between(5, 10))));
        pool.add(LootItem.lootTableItem(Items.GOLDEN_CARROT).setWeight(60).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 5))));
        pool.add(LootItem.lootTableItem(Items.CARROT).setWeight(100).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 14))));
        pool.add(LootItem.lootTableItem(Items.LEATHER_BOOTS).setWeight(50)
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.SWIFT_SNEAK), UniformGenerator.between(1.0F, 5f))));
        pool.add(it(Items.MUSIC_DISC_STAL, 40));
        pool.add(it(Items.JUKEBOX, 100));
        pool.add(LootItem.lootTableItem(Items.POTION).setWeight(50).apply(SetPotionFunction.setPotion(Potions.LUCK)));
        pool.add(it(Items.STICKY_PISTON, 50));

        // good drops
        pool.add(it(Items.TOTEM_OF_UNDYING, 5));
        pool.add(it(Items.ELYTRA, 4));
        pool.add(it(ItemRegistry.LORD_SOUL_RED, 3));
        pool.add(LootItem.lootTableItem(Items.GOLDEN_APPLE).setWeight(50).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 10))));
        pool.add(LootItem.lootTableItem(Items.ENCHANTED_GOLDEN_APPLE).setWeight(10).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))));

        pool.add(LootItem.lootTableItem(Items.WOODEN_SWORD).setWeight(60)
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.FIRE_ASPECT), UniformGenerator.between(1.0F, 5f)))
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.SHARPNESS), UniformGenerator.between(1.0F, 8f)))
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.SWEEPING_EDGE), UniformGenerator.between(1.0F, 5f))));
        pool.add(LootItem.lootTableItem(Items.IRON_CHESTPLATE).setWeight(40)
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.BLAST_PROTECTION), UniformGenerator.between(1.0F, 6f)))
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.BINDING_CURSE), ConstantValue.exactly(1)))
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.FIRE_PROTECTION), UniformGenerator.between(1.0F, 6f)))
                .apply(new SetEnchantmentsFunction.Builder().withEnchantment(impl.getOrThrow(Enchantments.PROJECTILE_PROTECTION), UniformGenerator.between(1.0F, 6f))));

        // chungus drops
        pool.add(LootItem.lootTableItem(Items.POTION).setWeight(15).apply(SetPotionFunction.setPotion(EffectRegistry.CHUNGUS_TONIC_POTION)));
        pool.add(LootItem.lootTableItem(Items.SPLASH_POTION).setWeight(3).apply(SetPotionFunction.setPotion(EffectRegistry.CHUNGUS_TONIC_POTION)));
        pool.add(it(ItemRegistry.CHUNGUS_DISC, 20));
        pool.add(it(BlockRegistry.CHUNGUS_MONOLITH, 60));
        pool.add(LootItem.lootTableItem(ItemRegistry.CHUNGUS_EMERALD).setWeight(100).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 10))));
        pool.add(it(WeaponRegistry.CHUNGUS_STAFF, 20));

        lootTableBiConsumer.accept(key, LootTable.lootTable().withPool(pool));
    }

    private static LootItem.Builder<?> it(ItemLike item, int weight) {
        return LootItem.lootTableItem(item).setWeight(weight);
    }
}