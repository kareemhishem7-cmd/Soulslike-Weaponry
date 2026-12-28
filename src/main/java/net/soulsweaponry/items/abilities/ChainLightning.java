package net.soulsweaponry.items.abilities;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.registry.DamageSourceRegistry;

import java.util.function.Consumer;

public class ChainLightning {

    public static void trigger(Level world, LivingEntity target, LivingEntity user, float damage, double boxExpansion, Consumer<LivingEntity> targetConsumer) {
        if (!world.isClientSide()) {
            Vec3 toPrimary  = new Vec3(target.getX(), target.getY(0.5f), target.getZ());
            targetConsumer.accept(target);

            // Lightning from player to target, was visually just in the way so disabling it for now
            //Vec3d fromPlayer = new Vec3d(user.getX(), user.getEyeY(), user.getZ());
            //ParticleHandler.chainLightning(world, fromPlayer, toPrimary);

            for (Entity e : world.getEntities(target,
                    target.getBoundingBox().inflate(boxExpansion),
                    ent -> ent instanceof LivingEntity && !ent.equals(user) && !user.isAlliedTo(ent)
                            && (!(ent instanceof OwnableEntity tameable) // exclude the users owned mobs such as wolves
                            || tameable.getOwner() == null
                            || !tameable.getOwner().equals(user)))) {
                LivingEntity secondary = (LivingEntity)e;
                world.playSound(null, secondary.blockPosition(), SoundRegistry.SHOCK, SoundSource.PLAYERS, 1f, 1f);
                secondary.hurt(DamageSourceRegistry.create(world, DamageSourceRegistry.PLAYER_LIGHTNING, user), damage);
                Vec3 toSecondary = new Vec3(secondary.getX(), secondary.getY(0.5f), secondary.getZ());
                ParticleHandler.chainLightning(world, toPrimary, toSecondary);
                targetConsumer.accept(secondary);
            }
        }
    }

    public static void trigger(Level world, LivingEntity target, LivingEntity user, float damage, double boxExpansion) {
        trigger(world, target, user, damage, boxExpansion, (e) -> {});
    }
}
