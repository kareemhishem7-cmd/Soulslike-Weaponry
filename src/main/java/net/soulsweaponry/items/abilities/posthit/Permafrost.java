package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.soulsweaponry.api.entitystats.EntityFrost;
import net.soulsweaponry.entitydata.FrostData;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;
import java.util.UUID;

public record Permafrost(int frostApplied, int permafrostDuration, int permafrostBaseAmp, float permafrostAmpPerLvl) implements IAbility {

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        int level = WeaponUtil.getUpgradeLevel(stack);
        FrostData.setFrostSource(target, attacker);
        FrostData.addFrost(target, this.frostApplied);
        target.addEffect(new MobEffectInstance(EffectRegistry.FREEZING, this.permafrostDuration, (int) (this.permafrostBaseAmp + this.permafrostAmpPerLvl * level)));
    }

    public static void iceExplosion(Level world, BlockPos pos, Entity affectedEntity, float baseAoeDamage, int amplifier) {
        iceExplosion(world, pos, affectedEntity, baseAoeDamage, amplifier, 0f, 1.25f);
    }

    public static void iceExplosion(Level world, BlockPos pos, Entity affectedEntity, float baseAoeDamage, int amplifier, float percentHealthDamage, double expansion) {
        if (world instanceof ServerLevel serverWorld) {
            UUID uuid = FrostData.getFrostSource(affectedEntity);
            Entity attacker = serverWorld.getEntity(uuid);
            AABB box = new AABB(pos).inflate(expansion);
            List<Entity> entities = world.getEntities(attacker, box);
            for (Entity entity : entities) {
                if (entity instanceof LivingEntity livingEntity) {
                    if (attacker != null) {
                        FrostData.setFrostSource(livingEntity, attacker);
                        if (livingEntity.isAlliedTo(attacker)) {
                            continue;
                        }
                    }
                    float damage = EntityFrost.getFrostTriggerDamage(livingEntity, baseAoeDamage + livingEntity.getMaxHealth() * percentHealthDamage);
                    livingEntity.hurt(world.damageSources().freeze(), damage);
                    livingEntity.addEffect(new MobEffectInstance(EffectRegistry.FREEZING, 200, amplifier));
                }
            }
            ParticleHandler.particleSphere(world, 300, pos.getX(), pos.getY() + .5f, pos.getZ(), ParticleEvents.ICE_PARTICLE, 1f);
        }
        world.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1f, 1f);
        world.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1f, .5f);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.freeze").withStyle(ChatFormatting.AQUA),
                Component.translatable("tooltip.soulsweapons.freeze_description", this.frostApplied).withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.permafrost").withStyle(ChatFormatting.DARK_AQUA),
                Component.translatable("tooltip.soulsweapons.permafrost_description_1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.permafrost_description_2").withStyle(ChatFormatting.GRAY)
        );
    }
}
