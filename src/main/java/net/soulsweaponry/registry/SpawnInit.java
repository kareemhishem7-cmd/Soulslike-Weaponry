package net.soulsweaponry.registry;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entity.mobs.BigChungus;
import net.soulsweaponry.entity.mobs.DarkSorcerer;
import net.soulsweaponry.entity.mobs.EvilForlorn;

public class SpawnInit {
    
    public static int spawnRateChungus = (int) ConfigConstructor.moderatly_sized_chungus_spawnweight;
    public static int spawnRateDemon = (int) ConfigConstructor.withered_demon_spawnweight;
    public static int spawnRateForlorn = (int) ConfigConstructor.evil_forlorn_spawnweight;

    public static void init() {

        BiomeModifications.addSpawn(BiomeSelectors.foundInTheNether(), MobCategory.MONSTER, EntityRegistry.WITHERED_DEMON, spawnRateDemon, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.MONSTER, EntityRegistry.BIG_CHUNGUS, spawnRateChungus, 4, 8);
        BiomeModifications.addSpawn(BiomeSelectors.foundInTheNether(), MobCategory.MONSTER, EntityRegistry.EVIL_FORLORN, spawnRateForlorn, 1, 1);

        SpawnPlacements.register(EntityRegistry.WITHERED_DEMON, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(EntityRegistry.BIG_CHUNGUS, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BigChungus::canSpawnInDark);
        SpawnPlacements.register(EntityRegistry.EVIL_FORLORN, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EvilForlorn::canSpawn);
        SpawnPlacements.register(EntityRegistry.DARK_SORCERER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, DarkSorcerer::canSpawn);
    }
}
