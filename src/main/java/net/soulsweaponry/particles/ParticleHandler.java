package net.soulsweaponry.particles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.networking.PacketHelper;
import net.soulsweaponry.networking.S2C.packets.*;
import org.joml.Vector3f;

import java.util.*;

public class ParticleHandler {

    // Universal random for all the methods.
    private static final Random RANDOM = new Random();
    // Cache for outburst particles so no re-calculation is required.
    private static final Map<String, Vec3[]> PARTICLE_OUTBURST_CACHE = new HashMap<>();

    /**
     * Summon particles going out in random directions.
     * @param world world, either server or client sided
     * @param amount amount of particles
     * @param x x cord
     * @param y y cord
     * @param z z cord
     * @param particleMap map containing the particle and velocity divider used in calculations to make the particles go in specific directions
     * @param sizeMod overall size modifier for the whole explosion
     * <p></p>
     * Example usage: <p></p>
     * {@code Map<ParticleOptions, Vec3> map = new HashMap<>();
     * map.put(ParticleTypes.SOUL_FIRE_FLAME, new Vec3(2, 8, 2));
     * map.put(new ItemParticleOption(ParticleTypes.ITEM, Items.STONE.getDefaultInstance()), new Vec3(1, 2, 1));
     * ParticleHandler.particleOutburstMap(world, 150, targetArea.getX(), targetArea.getY() + .1f, targetArea.getZ(), map, 1f);}
     */
    public static void particleOutburstMap(Level world, int amount, double x, double y, double z, Map<ParticleOptions, Vec3> particleMap, float sizeMod) {
        for (ParticleOptions particle : particleMap.keySet()) {
            particleOutburst(world, amount, x, y, z, particle, particleMap.get(particle), sizeMod);
        }
    }

    /**
     * Summon particles forming a sphere.
     * @param world world, either server or client sided
     * @param amount amount of particles
     * @param x x cord
     * @param y y cord
     * @param z z cord
     * @param particles list containing the particles
     * @param sizeMod overall size modifier for the whole sphere
     * <p></p>
     * Example usage: <p></p>
     * {@code List<ParticleOptions> list = new ArrayList<>();
     * list.add(ParticleTypes.LARGE_SMOKE);
     * list.add(ParticleTypes.FLAME);
     * ParticleHandler.particleSphereList(world, 150, targetArea.getX(), targetArea.getY(), targetArea.getZ(), list, 1f);}
     */
    public static void particleSphereList(Level world, int amount, double x, double y, double z, float sizeMod, ParticleOptions... particles) {
        for (ParticleOptions particle : particles) {
            particleSphere(world, amount, x, y, z, particle, sizeMod);
        }
    }

    public static void particleSphereList(Level world, int amount, double x, double y, double z, List<ParticleOptions> particles, float sizeMod) {
        for (ParticleOptions particle : particles) {
            particleSphere(world, amount, x, y, z, particle, sizeMod);
        }
    }

    /**
     * Spawn chain lightning particles between the two vectors. This method transform the Vec3d into Vector3f before either
     * spawning the particles directly or sending a packet if the world is server side.
     * @param world world
     * @param from starting point
     * @param to end point
     */
    public static void chainLightning(Level world, Vec3 from, Vec3 to) {
        chainLightning(world, new Vector3f((float)from.x, (float)from.y, (float)from.z), new Vector3f((float)to.x, (float)to.y, (float)to.z));
    }

    /**
     * Spawn chain lightning particles between the two vectors.
     * @param world world
     * @param from starting point
     * @param to end point
     */
    public static void chainLightning(Level world, Vector3f from, Vector3f to) {
        if (world.isClientSide()) {
            ChainLightningHandler.spawnChainLightning(world, from, to);
        } else {
            ChainLightningS2C pkt = new ChainLightningS2C(from, to);
            PacketHelper.sendToAllPlayersS2C((ServerLevel) world, BlockPos.containing(from.x(), from.y(), from.z()), pkt);
        }
    }

    /**
     * Do note that this will put the particles in the same position as the others since nothing is randomized in the packet calculations.
     */
    public static void singleParticleList(Level world, double x, double y, double z, double velX, double velY, double velZ, ParticleOptions... particles) {
        for (ParticleOptions particle : particles) {
            singleParticle(world, particle, x, y, z, velX, velY, velZ);
        }
    }

    /**
     * Alternative: serverWorld.spawnParticles(...);
     */
    public static void singleParticle(Level world, ParticleOptions particle, double x, double y, double z, double velX, double velY, double velZ) {
        if (world.isClientSide()) {
            world.addParticle(particle, x, y, z, velX, velY, velZ);
        } else {
            SingleParticleS2C pkt = new SingleParticleS2C(particle, x, y, z, velX, velY, velZ);
            PacketHelper.sendToAllPlayersS2C((ServerLevel) world, BlockPos.containing(x, y, z), pkt);
        }
    }

    public static void particleOutburst(Level world, int amount, double x, double y, double z, ParticleOptions particle, Vec3 velDivider, float sizeMod) {
        // Generate a cache key based on the particle settings
        String cacheKey = generateCacheKey(amount, velDivider, sizeMod);
        // Get particle velocities from cache or generate if not available
        Vec3[] particleVelocities = PARTICLE_OUTBURST_CACHE.computeIfAbsent(cacheKey, key ->
                getParticleOutburstCordsArray(amount, velDivider, sizeMod));
        if (world.isClientSide()) {
            for (Vec3 vec : particleVelocities) {
                world.addParticle(particle, x, y, z, vec.x, vec.y, vec.z);
            }
        } else {
            ParticleOutburstS2C pkt = new ParticleOutburstS2C(particle, x, y, z, amount,
                    velDivider.x, velDivider.y, velDivider.z, sizeMod);
            PacketHelper.sendToAllPlayersS2C((ServerLevel) world, BlockPos.containing(x, y, z), pkt);
        }
    }

    public static void particleSphere(Level world, int amount, double x, double y, double z, ParticleOptions particle, float sizeMod) {
        if (world.isClientSide()) {
            List<Vec3> list = getSphereParticleCords(amount, sizeMod);
            for (Vec3 vec : list) {
                world.addParticle(particle, x, y, z, vec.x(), vec.y(), vec.z());
            }
        } else {
            ParticleSphereS2C pkt = new ParticleSphereS2C(particle, x, y, z, amount, sizeMod);
            PacketHelper.sendToAllPlayersS2C((ServerLevel) world, BlockPos.containing(x, y, z), pkt);
        }
    }

    public static void flashParticle(Level world, double x, double y, double z, int color, float expansion) {
        if (world.isClientSide()) {
            float red = ((color >> 16) & 0xFF) / 255f;
            float green = ((color >> 8) & 0xFF) / 255f;
            float blue = ( color & 0xFF) / 255f;
            Particle flash = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.FLASH, x, y, z, 0, 0, 0);
            flash.setBoundingBox(new AABB(BlockPos.containing(x, y, z)).inflate(expansion));
            flash.setColor(red, green, blue);
        } else {
            FlashParticleS2C pkt = new FlashParticleS2C(x, y, z, color, expansion);
            PacketHelper.sendToAllPlayersS2C((ServerLevel) world, BlockPos.containing(x, y, z), pkt);
        }
    }

    /**
     * Returns a list of Vec3 which contains the velocity vectors that should apply to a particle that goes in random directions.
     * @param particleAmount amount
     * @param velDividers modify the position by dividing the general direction they go
     * @param sizeMod modify the whole explosion size
     * @return list of velocity vectors for the particle
     */
    public static List<Vec3> getParticleOutburstCords(int particleAmount, Vec3 velDividers, double sizeMod) {
        List<Vec3> list = new ArrayList<>(particleAmount);
        double d = RANDOM.nextGaussian() * 0.05D;
        double e = RANDOM.nextGaussian() * 0.05D;
        double f = RANDOM.nextGaussian() * 0.05D;
        for (int j = 0; j < particleAmount; ++j) {
            double newX = (RANDOM.nextDouble() - 0.5D + RANDOM.nextGaussian() * 0.15D + d) * sizeMod;
            double newZ = (RANDOM.nextDouble() - 0.5D + RANDOM.nextGaussian() * 0.15D + e) * sizeMod;
            double newY = (RANDOM.nextDouble() - 0.5D + RANDOM.nextGaussian() * 0.15D + f) * sizeMod;
            list.add(new Vec3(newX / velDividers.x(), newY / velDividers.y(), newZ / velDividers.z()));
        }
        return list;
    }

    public static Vec3[] getParticleOutburstCordsArray(int particleAmount, Vec3 velDividers, double sizeMod) {
        Vec3[] results = new Vec3[particleAmount];
        double d = RANDOM.nextGaussian() * 0.05D;
        double e = RANDOM.nextGaussian() * 0.05D;
        double f = RANDOM.nextGaussian() * 0.05D;
        for (int j = 0; j < particleAmount; ++j) {
            double newX = (RANDOM.nextDouble() - 0.5D + RANDOM.nextGaussian() * 0.15D + d) * sizeMod;
            double newZ = (RANDOM.nextDouble() - 0.5D + RANDOM.nextGaussian() * 0.15D + e) * sizeMod;
            double newY = (RANDOM.nextDouble() - 0.5D + RANDOM.nextGaussian() * 0.15D + f) * sizeMod;
            results[j] = new Vec3(newX / velDividers.x(), newY / velDividers.y(), newZ / velDividers.z());
        }
        return results;
    }

    // Helper method to generate a unique cache key for particle configurations
    private static String generateCacheKey(int amount, Vec3 velDivider, float sizeMod) {
        return amount + ":" + velDivider.x + "," + velDivider.y + "," + velDivider.z + ":" + sizeMod;
    }

    /**
     * Returns a list of Vec3 which contains the velocity vectors that should apply to a particle forms a circle.
     * @param points amount of particles
     * @param sizeModifier modifies the size of the circle
     * @return list of velocity vectors for the particle
     */
    public static List<Vec3> getSphereParticleCords(double points, float sizeModifier) {
        List<Vec3> list = new ArrayList<>();
        double phi = Math.PI * (3. - Math.sqrt(5.));
        for (int i = 0; i < points; i++) {
            double velocityY = 1 - (i/(points - 1)) * 2;
            double radius = Math.sqrt(1 - velocityY*velocityY);
            double theta = phi * i;
            double velocityX = Math.cos(theta) * radius;
            double velocityZ = Math.sin(theta) * radius;
            Vec3 vec = new Vec3(velocityX * sizeModifier, velocityY * sizeModifier, velocityZ * sizeModifier);
            list.add(vec);
        }
        return list;
    }
}