package net.soulsweaponry.entity.util;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.registry.ParticleRegistry;

import java.util.ArrayList;
import java.util.List;

public class DeathSpiralLogic {

    private final Vec3 pos;
    private final float radius;
    private int age;
    private boolean switchParticle = true;
    private final List<List<Vec3>> spirals;

    public DeathSpiralLogic(Vec3 pos, float radius) {
        this.pos = pos;
        this.radius = radius;
        this.spirals = this.getSpirals();
    }

    public void tick(Level world, Vec3 origin) {
        this.age++;
        if (world.isClientSide()) {
            for (List<Vec3> list : spirals) {
                if (!list.isEmpty()) {
                    ParticleOptions type = this.switchParticle ? ParticleRegistry.DAZZLING_PARTICLE : ParticleRegistry.DARK_STAR;
                    Vec3 vec = new Vec3(list.getFirst().x(), list.getFirst().y(), list.getFirst().z()).add(origin);
                    world.addParticle(type, vec.x(), vec.y(), vec.z(),
                            0, 0, 0);
                    this.switchParticle = !switchParticle;
                    list.removeFirst();
                }
            }
        }
    }

    private List<List<Vec3>> getSpirals() {
        List<Vec3> list1 = new ArrayList<>();
        List<Vec3> list2 = new ArrayList<>();
        List<List<Vec3>> list3 = new ArrayList<>();
        float r = this.radius;
        for (int theta = 0; theta < 360; theta++) {
            if (theta % 2 == 0) {
                double x0 = this.pos.x();
                double y0 = this.pos.y() + 3;
                double z0 = this.pos.z();
                double x = x0 + r * Math.cos(theta * Math.PI / 180);
                double z = z0 + r * Math.sin(theta * Math.PI / 180);
                list1.add(new Vec3(x, this.pos.y() + theta * Math.PI/180, z));
                list2.add(new Vec3(x, y0 + r * Math.tan(theta * Math.PI / 180), z));
            }
        }
        list3.add(list1);
        list3.add(list2);
        return list3;
    }

    public boolean isFinished() {
        int i = 0;
        for (List<Vec3> list : this.spirals) {
            i += list.size();
        }
        return i == 0;
    }
}
