package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.ParticleRegistry;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

public class DamagingWarmupEntityEvents {

    public static final Map<Integer, BiConsumer<DamagingWarmupEntity, OtherAttributes>> EVENTS = new HashMap<>();
    private static int idCounter = 0;
    public static final int SPAWN_FIRE = getEventId();
    public static final int SPAWN_MOLTEN_METAL = getEventId();
    public static final int SPAWN_LIGHTNING = getEventId();

    static {
        EVENTS.put(SPAWN_FIRE, (entity, otherAttributes) -> {
            Level world = entity.getCommandSenderWorld();
            if (world.getBlockState(entity.blockPosition()).isAir()) {
                world.setBlockAndUpdate(entity.blockPosition(), Blocks.FIRE.defaultBlockState());
            }
            if (entity.getParticleAmountMod() > 0) {
                Map<ParticleOptions, Vec3> map = Map.of(ParticleTypes.WAX_ON, entity.getParticleVec(), ParticleTypes.FLAME, entity.getParticleVec(), ParticleRegistry.SUN_PARTICLE, entity.getParticleVec());
                ParticleHandler.particleOutburstMap(world, Math.min(30 * (int) entity.getParticleAmountMod(), 100), entity.getX(), entity.getY(), entity.getZ(), map, 0.4f);
            }
        });
        EVENTS.put(SPAWN_MOLTEN_METAL, (entity, otherAttributes) -> {
            Level world = entity.getCommandSenderWorld();
            MoltenMetal crack = new MoltenMetal(world, otherAttributes.newEntityRadius);
            crack.setBaseDamage(otherAttributes.newEntityDamage);
            crack.setOwner(entity.getOwner());
            crack.setYRot(entity.getYRot());
            crack.setPosRaw(entity.getX(), entity.getY(), entity.getZ());
            world.addFreshEntity(crack);
        });
        EVENTS.put(SPAWN_LIGHTNING, (entity, otherAttributes) -> {
            Level world = entity.getCommandSenderWorld();
            if (world.canSeeSky(entity.blockPosition())) {
                LightningBolt lightningEntity = new LightningBolt(EntityType.LIGHTNING_BOLT, world);
                lightningEntity.setPosRaw(entity.getX(), entity.getY(), entity.getZ());
                world.addFreshEntity(lightningEntity);
            }
        });
    }

    private static int getEventId() {
        return idCounter++;
    }

    /**
     * Used in the {@link #EVENTS} {@link BiConsumer} to give additional values to the stuff the event does, like for example
     * providing damage and radius values to the {@link MoltenMetal} entities spawned in the {@link #SPAWN_MOLTEN_METAL}
     * event without relying on the original {@link DamagingWarmupEntity}
     */
    public record OtherAttributes(float newEntityDamage, float newEntityRadius) {

        public OtherAttributes() {
            this(0f, 0f);
        }

        public static OtherAttributes getInstanceFromNbt(CompoundTag nbt) {
            return new OtherAttributes(nbt.getFloat("NewEntityDamage"), nbt.getFloat("NewEntityRadius"));
        }

        public void writeCustomDataToNbt(CompoundTag nbt) {
            nbt.putFloat("NewEntityDamage", this.newEntityDamage);
            nbt.putFloat("NewEntityRadius", this.newEntityRadius);
        }
    }
}
