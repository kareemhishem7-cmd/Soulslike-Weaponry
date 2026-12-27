package net.soulsweaponry.items.abilities.stoppedusing;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.entity.projectile.noclip.HolyMoonlightPillar;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.*;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record Moonfall(
        int pillarAmount, float bonusPillarPerLvl, float pillarRadius,
        float damage, float bonusDamagePerLvl, float bonusDamageEnchantMod,
        float knockup, float bonusKnockupPerLvl,
        int minCooldown, int cooldown, int reducedCooldownPerLvl, int reducedCooldownPerEffectAmp
) implements IChargeToUse {

    @Override
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (user instanceof Player player && world instanceof ServerLevel serverWorld) {
            if (ticksUsed >= 10) {
                int emp = player.hasEffect(EffectRegistry.MOON_HERALD) ?
                        this.reducedCooldownPerEffectAmp * player.getEffect(EffectRegistry.MOON_HERALD).getAmplifier() : 0;
                int lvl = WeaponUtil.getUpgradeLevel(stack);
                int ruptures = this.getRuptureAmount(lvl);
                Vec3 vecBlocksAway = player.getLookAngle().scale(3).add(player.position());
                BlockPos targetArea = new BlockPos((int)vecBlocksAway.x, (int)user.getY(), (int)vecBlocksAway.z);
                float power = this.damage + this.bonusDamagePerLvl * lvl;
                float knockup = this.knockup + this.bonusKnockupPerLvl * lvl;
                for (Entity entity : world.getEntities(player, new AABB(targetArea).inflate(3))) {
                    if (entity instanceof LivingEntity target) {
                        entity.hurt(DamageSourceRegistry.create(world, DamageSourceRegistry.OBLITERATED, player),
                                power + this.bonusDamageEnchantMod * EnchantmentHelper.modifyDamage(serverWorld, stack, target, world.damageSources().playerAttack(player), 0));
                        entity.push(0, this.knockup, 0);
                    }
                }
                WeaponUtil.doConsumerOnLine(world, user.getYRot() + 90, user.position(), 4, ruptures, 1.75f,
                        (Vec3 position, Integer warmup, Float yaw) -> {
                            HolyMoonlightPillar pillar = new HolyMoonlightPillar(EntityRegistry.HOLY_MOONLIGHT_PILLAR, world);
                            pillar.setOwner(user);
                            pillar.setParticleAmountMod(1f);
                            pillar.setRadius(this.pillarRadius);
                            pillar.setBaseDamage(power);
                            pillar.setKnockUp(knockup);
                            pillar.setWarmup(warmup);
                            pillar.setPosRaw(position.x(), position.y(), position.z());
                            world.addFreshEntity(pillar);
                        }
                );
                if (!player.isCreative()) {
                    this.applyItemCooldown(stack.getItem(), player,
                            Math.max(this.minCooldown, this.cooldown - lvl * this.reducedCooldownPerLvl - emp));
                    stack.hurtAndBreak(5, player, WeaponUtil.getActiveHandSlot(player));
                }
                world.playSound(player, targetArea, SoundRegistry.MOONLIGHT_BIG_EVENT, SoundSource.PLAYERS, 1f, 1f);
                world.playSound(player, targetArea, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1f, 1f);
                ParticleHandler.particleOutburstMap(player.level(), 150, vecBlocksAway.x(), user.getY(), vecBlocksAway.z(), ParticleEvents.MOONFALL_MAP, 1f);
            }
        }
    }

    private int getRuptureAmount(int lvl) {
        return (int) (this.pillarAmount + this.bonusPillarPerLvl * lvl);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.moonfall").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                Component.translatable("tooltip.soulsweapons.moonfall.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.moonfall.2", this.getRuptureAmount(WeaponUtil.getUpgradeLevel(stack))).withStyle(ChatFormatting.GRAY)
        );
    }
}
