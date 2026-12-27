package net.soulsweaponry.entity.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.soulsweaponry.config.BossConfig;

public class SoulReaperGhost extends Remnant {

    public SoulReaperGhost(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
    }

    public static AttributeSupplier.Builder createGhostAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.FOLLOW_RANGE, 30D)
                .add(Attributes.MAX_HEALTH, BossConfig.familiar_ghost_health)
                .add(Attributes.ARMOR, BossConfig.familiar_ghost_armor)
                .add(Attributes.MOVEMENT_SPEED, 0.3000000003D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.level().addParticle(ParticleTypes.SOUL, this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D), 0.0D, 0.0D, 0.0D);
    }

    @Override
    public void initEquip() {
    }

    @Override
    protected SoundEvent getStepSound() {
        return null;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }
    
}
