package net.soulsweaponry.entity.util;

import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class RandomSummonPos {

    private final Level world;
    private final RandomSource random;
    private final int spawnAmount;
    private final int maxFails;
    private final BlockPos start;
    private final int radius;
    private final int minYOffset;
    private final int maxYOffset;
    private final Consumer<Vec3> consumer;

    /**
     * Helper class that handles spawning of enemies during boss fights.
     * @param world world
     * @param random random (of minecraft's own {@link RandomSource} class)
     * @param spawnAmount amount of entities to spawn
     * @param maxFails max amount of fails before aborting
     * @param start start position/center position
     * @param radius radius out from {@code start} for position calculations
     * @param minYOffset min Y offset from {@code start} position (handled by doing {@code start.getY() - minYOffset}
     * @param maxYOffset max Y offset from {@code start} position (handled by doing {@code start.getY() + maxYOffset}
     * @param consumer method call to handle actual spawning of the entity, called as soon as positions have been calculated and are ready
     */
    public RandomSummonPos(Level world, RandomSource random, int spawnAmount, int maxFails, BlockPos start, int radius, int minYOffset, int maxYOffset, Consumer<Vec3> consumer) {
        this.world = world;
        this.random = random;
        this.spawnAmount = spawnAmount;
        this.maxFails = maxFails;
        this.start = start;
        this.radius = radius;
        this.minYOffset = minYOffset;
        this.maxYOffset = maxYOffset;
        this.consumer = consumer;
    }

    public void applySummonSpawns() {
        int spawns = 0;
        int fails = 0;
        while (spawns < this.spawnAmount) {
            if (fails >= this.maxFails) {
                break;
            }
            BlockPos blockPos = this.getRandomValidSpawn();
            if (blockPos != null) {
                Vec3 pos = blockPos.getCenter();
                this.consumer.accept(pos);
                spawns++;
            } else {
                fails++;
            }
        }
    }

    @Nullable
    public BlockPos getRandomValidSpawn() {
        int xOffset = this.random.nextInt(radius * 2) - radius;
        int zOffset = this.random.nextInt(radius * 2) - radius;
        int spawnX = this.start.getX() + xOffset;
        int spawnZ = this.start.getZ() + zOffset;
        int minY = this.start.getY() - minYOffset;
        int maxY = this.start.getY() + maxYOffset;
        BlockPos spawnPos = null;
        for (int y = maxY; y >= minY; y--) {
            BlockPos currentPos = new BlockPos(spawnX, y, spawnZ);
            if (this.isValidSpawn(currentPos)) {
                spawnPos = currentPos;
                break;
            }
        }
        return spawnPos;
    }

    public boolean isValidSpawn(BlockPos pos) {
        return this.world.getBlockState(pos).isAir() && !this.world.getBlockState(pos.below()).isAir();
    }
}