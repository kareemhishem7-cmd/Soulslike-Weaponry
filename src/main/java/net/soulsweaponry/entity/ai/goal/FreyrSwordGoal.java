package net.soulsweaponry.entity.ai.goal;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entity.mobs.FreyrSwordEntity;
import net.soulsweaponry.registry.DamageSourceRegistry;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.util.WeaponUtil;

import java.util.EnumSet;

public class FreyrSwordGoal extends Goal {

    private final FreyrSwordEntity entity;
    private int attackTicks;
    private final double[][] hitFrames = {{6, 1.0}, {13, 1.0}, {20, 1.1}, {29, 1.25}}; //Frames and damage modifier
    /* private double[][] hitFrames = {
        {0.5417, 0.6667},
        {1.2083, 1.3333},
        {1.875, 2},
        {2.7917, 2.9167}
    }; */
    private final double animationFrameCap = 3.5D;
    
    public FreyrSwordGoal(FreyrSwordEntity entity) {
        this.entity = entity;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.entity.getTarget();
        return this.entity.getOwner() != null && target != null && target.isAlive() && this.entity.canAttack(target);
    }

    @Override
    public boolean canContinueToUse() {
        if (this.entity.getOwner() != null && this.entity.getTarget() != null) {
            if (!this.entity.isBlockPosNullish(this.entity.getStationaryPos()) /* != null */ && this.entity.distanceToSqr(this.entity.getTarget()) > this.entity.getFollowRange()) {
                this.stop();
                return false;
            } else if (this.entity.getOwner().distanceToSqr(this.entity.getTarget()) > this.entity.getFollowRange()) {
                this.stop();
                return false;
            }
        }
        return super.canContinueToUse();
    }

    @Override
    public void stop() {
        super.stop();
        this.entity.setAnimationAttacking(false);
        this.attackTicks = 0;
        this.entity.setTarget(null);
    }

    @Override
    public void tick() {
        LivingEntity target = this.entity.getTarget();
        if (target != null) {
            this.attackTarget(target, this.entity.level());
        }
    }

    private void attackTarget(LivingEntity target, Level world) {
        this.attackTicks++;
        if (this.attackTicks >= this.animationFrameCap*10) this.attackTicks = 0;
        this.entity.getLookControl().setLookAt(target);
        Vec3 vecTarget = this.entity.getLookAngle().add(target.position());
        this.entity.absMoveTo(vecTarget.x(), vecTarget.y(), vecTarget.z());
        this.entity.setAnimationAttacking(true);
        DamageSource source = DamageSourceRegistry.create(this.entity.level(), DamageSourceRegistry.FREYR_SWORD, this.entity, this.entity.getOwner());
        if (this.entity.level() instanceof ServerLevel serverWorld) {
            for (double[] hitFrame : this.hitFrames) {
                if (this.attackTicks == hitFrame[0]) {
                    if (target.hurt(source, (float) (this.getAttackDamage(serverWorld, target) * hitFrame[1]))) {
                        EnchantmentHelper.doPostAttackEffectsWithItemSource(serverWorld, target, source, this.entity.getStack());
                        ParticleHandler.singleParticle(this.entity.level(), ParticleTypes.SWEEP_ATTACK, target.getX(), target.getEyeY(), target.getZ(), 0, 0, 0);
                        world.playSound(null, this.entity.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, .8f, 1f);
                    }
                }
            }
        }
    }

    public float getAttackDamage(ServerLevel world, LivingEntity target) {
        return ConfigConstructor.sword_of_freyr_damage + ConfigConstructor.sword_of_freyr_entity_bonus_damage_per_level
                * WeaponUtil.getUpgradeLevel(this.entity.getStack()) + ConfigConstructor.sword_of_freyr_entity_bonus_enchant_damage_mod
                * EnchantmentHelper.modifyDamage(world, this.entity.getStack(), target, this.entity.damageSources().mobAttack(this.entity), 0);
    }
}
