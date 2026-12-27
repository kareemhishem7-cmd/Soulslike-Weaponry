package net.soulsweaponry.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;

public class EntityLookUtil {

    /**
     * Returns a normalized direction vector pointing from the boss's eye position
     * toward the center of targetPos.
     */
    public static Vec3 getDirectionTo(Entity entity, BlockPos targetPos) {
        Vec3 origin = entity.getEyePosition();
        Vec3 target = new Vec3(
                targetPos.getX() + 0.5,
                targetPos.getY() + 0.5,
                targetPos.getZ() + 0.5
        );
        return target.subtract(origin).normalize();
    }

    /**
     * Given a unit direction vector (e.g. from getDirectionTo), return the block position
     * exactly "distance" blocks along that ray from the boss's feet.
     */
    public static BlockPos getBlockPosAhead(Entity entity, Vec3 direction, double distance) {
        Vec3 start = entity.position();
        Vec3 end = start.add(direction.scale(distance));
        return BlockPos.containing(end.x, end.y, end.z);
    }

    /**
     * Derive a vanilla-yaw (degrees) from a direction vector.
     * Yaw is 0 when looking along +Z, 90 deg along –X, etc.
     */
    public static float getYawFromDirection(Vec3 dir) {
        return (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
    }

    /**
     * Derive a vanilla-pitch (degrees) from a direction vector.
     * Pitch is 0 when horizontal, positive looking down, negative looking up.
     */
    public static float getPitchFromDirection(Vec3 dir) {
        double horiz = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
        return (float) -Math.toDegrees(Math.atan2(dir.y, horiz));
    }

    /**
     * Gets the block position {@code blocksOut} blocks away based on the yaw of the entity,
     * where the Y coordinate is equal to the Y of the entity.
     * NOTE: For geckolib entities (especially bosses), the result pos is inconsistent
     * for some reason, always slightly to the left or right of the boss.
     */
    public static BlockPos getBlockAhead(Entity entity, int blocksOut) {
        double yawRad = Math.toRadians(entity.getYRot());
        double dx = -Math.sin(yawRad);
        double dz =  Math.cos(yawRad);
        double x = entity.getX() + dx * blocksOut;
        double y = entity.getY();
        double z = entity.getZ() + dz * blocksOut;
        return BlockPos.containing(x, y, z);
    }

    public static void addParticleToCorners(AABB box, Level world) {
        double minX = box.min(Direction.Axis.X), maxX = box.max(Direction.Axis.X);
        double minY = box.min(Direction.Axis.Y), maxY = box.max(Direction.Axis.Y);
        double minZ = box.min(Direction.Axis.Z), maxZ = box.max(Direction.Axis.Z);
        System.out.println("Box corners:");
        for (int xi = 0; xi < 2; xi++) {
            for (int yi = 0; yi < 2; yi++) {
                for (int zi = 0; zi < 2; zi++) {
                    double x = (xi == 0) ? minX : maxX;
                    double y = (yi == 0) ? minY : maxY;
                    double z = (zi == 0) ? minZ : maxZ;
                    Vec3 corner = new Vec3(x, y, z);
                    System.out.println(corner);
                    ParticleHandler.particleOutburstMap(world, 10, corner.x(), corner.y(), corner.z(), ParticleEvents.SOUL_FLAME_SMALL_OUTBURST_MAP, 0.01f);
                }
            }
        }
    }
}
