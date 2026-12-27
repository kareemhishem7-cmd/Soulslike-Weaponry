package net.soulsweaponry.entity.util;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class BlackflameSnakeUtil {

    /**
     * Get two lists, one with the left side of the curve, the other with the right. Meant for easier spawning of entities
     * so they spawn from the start position and stop at the end, unlike {@link #getAllPositions(float, float, Vec3, Vec3)}
     * which returns all positions at once, making looping and spawning over them will spawn them on non-consistent positions.
     */
    public static List<List<Vec3>> getCurvedPositions(float entityYaw, float radius, Vec3 start, Vec3 end) {
        List<List<Vec3>> curvedPositions = new ArrayList<>();
        curvedPositions.add(getPositionsFromSide(true, entityYaw, radius, start, end));
        curvedPositions.add(getPositionsFromSide(false, entityYaw, radius, start, end));
        return curvedPositions;
    }

    public static List<Vec3> getAllPositions(float yaw, float radius, Vec3 start, Vec3 end) {
        ArrayList<Vec3> positions = new ArrayList<>();
        yaw += 90;
        double ra = Math.toRadians(yaw);
        Vec3 s = start.add(Math.cos(ra) * radius, 0, Math.sin(ra) * radius);
        Vec3 endLeft = null;
        Vec3 endRight = null;
        for (int i = 90; i < 270; i++) {
            if (i % 8 == 0) {
                double rad = Math.toRadians(yaw + i);
                double x = radius * Math.cos(rad);
                double z = radius * Math.sin(rad);
                Vec3 pos = new Vec3(x, 0, z).add(s);
                if (i == 264) {
                    endLeft = pos;
                }
                if (i == 96) {
                    endRight = pos;
                }
                positions.add(pos);
            }
        }
        if (endLeft != null && endRight != null) {
            Vec3 start1 = endLeft;
            Vec3 between = new Vec3(end.x() - start1.x(), end.y() - start1.y(), end.z() - start1.z());
            int len = Mth.floor(between.length());
            for (int i = 0; i < len; i++) {
                start1 = start1.add(between.scale((double) 1 / len));
                positions.add(new Vec3(start1.x(), start1.y(), start1.z()));
            }
            Vec3 start2 = endRight;
            Vec3 between2 = new Vec3(end.x() - start2.x(), end.y() - start2.y(), end.z() - start2.z());
            int len2 = Mth.floor(between2.length());
            for (int i = 0; i < len2; i++) {
                start2 = start2.add(between2.scale((double) 1 / len));
                positions.add(new Vec3(start2.x(), start2.y(), start2.z()));
            }
        }
        return positions;
    }

    //int i = 180; i > 90; i-- right
    //int i = 180; i < 270; i++ left
    public static List<Vec3> getPositionsFromSide(boolean leftSide, float yaw, float radius, Vec3 start, Vec3 end) {
        ArrayList<Vec3> positions = new ArrayList<>();
        yaw += 90;
        double ra = Math.toRadians(yaw);
        Vec3 s = start.add(Math.cos(ra) * radius, 0, Math.sin(ra) * radius);
        Vec3 endPos = null;
        int i = 180;
        while (leftSide ? i < 270 : i > 90) {
            if (i % 8 == 0) {
                double rad = Math.toRadians(yaw + i);
                double x = radius * Math.cos(rad);
                double z = radius * Math.sin(rad);
                Vec3 pos = new Vec3(x, 0, z).add(s);
                if (i == (leftSide ? 264 : 96)) {
                    endPos = pos;
                }
                positions.add(pos);
            }
            if (leftSide) {
                i++;
            } else {
                i--;
            }
        }
        if (endPos != null) {
            positions.addAll(getPosOfLine(endPos, end));
        }
        return positions;
    }

    public static List<Vec3> getPosOfLine(Vec3 targetPos, Vec3 end) {
        ArrayList<Vec3> positions = new ArrayList<>();
        Vec3 between = new Vec3(end.x() - targetPos.x(), end.y() - targetPos.y(), end.z() - targetPos.z());
        int len = Mth.floor(between.length());
        for (int j = 0; j < len; j++) {
            targetPos = targetPos.add(between.scale((double) 1 / len));
            positions.add(new Vec3(targetPos.x(), targetPos.y(), targetPos.z()));
        }
        return positions;
    }
}
