package net.soulsweaponry.util;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class DebugParticles {

    public static void spawnBoxCorners(ServerLevel world, AABB box, ParticleOptions particle, int countPerCorner) {
        for (Vec3 c : corners(box)) {
            world.sendParticles(particle, c.x, c.y, c.z, countPerCorner,
                    0.0, 0.0, 0.0, 0.0); // no spread, no speed
        }
    }

    private static Vec3[] corners(AABB b) {
        double x1 = b.minX, y1 = b.minY, z1 = b.minZ;
        double x2 = b.maxX, y2 = b.maxY, z2 = b.maxZ;
        return new Vec3[] {
                new Vec3(x1, y1, z1),
                new Vec3(x1, y1, z2),
                new Vec3(x1, y2, z1),
                new Vec3(x1, y2, z2),
                new Vec3(x2, y1, z1),
                new Vec3(x2, y1, z2),
                new Vec3(x2, y2, z1),
                new Vec3(x2, y2, z2),
        };
    }
}
