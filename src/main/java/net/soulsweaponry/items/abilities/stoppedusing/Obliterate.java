package net.soulsweaponry.items.abilities.stoppedusing;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.DamageSourceRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record Obliterate(
        float baseDamage, float bonusDamagePerLvl, float enchantBonusModifier,
        float yVelocity, double aoeExpansion, double rangeOutwards,
        int minCooldown, int cooldown, int reducedCooldownPerLvl
) implements IChargeToUse {

    @Override
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (user instanceof Player player && !player.getCooldowns().isOnCooldown(stack.getItem())) {
            if (ticksUsed >= 10 && world instanceof ServerLevel serverWorld) {
                this.applyItemCooldown(stack.getItem(), player, this.getScaledCooldownSmash(stack));
                stack.hurtAndBreak(3, player, WeaponUtil.getActiveHandSlot(player));
                Vec3 vecBlocksAway = player.getLookAngle().scale(this.rangeOutwards).add(player.position());
                BlockPos targetArea = new BlockPos((int)vecBlocksAway.x, (int) user.getY(), (int) vecBlocksAway.z);
                AABB aoe = new AABB(targetArea).inflate(this.aoeExpansion);
                List<Entity> entities = world.getEntities(player, aoe);
                float power = this.baseDamage + WeaponUtil.getUpgradeLevel(stack) * this.bonusDamagePerLvl;
                for (Entity entity : entities) {
                    if (entity instanceof LivingEntity target) {
                        entity.hurt(DamageSourceRegistry.create(world, DamageSourceRegistry.OBLITERATED, player),
                                power + this.enchantBonusModifier * EnchantmentHelper.modifyDamage(serverWorld, stack, target, world.damageSources().playerAttack(player), 0));
                        entity.push(0, this.yVelocity, 0);
                    }
                }
                world.playSound(null, targetArea, SoundRegistry.NIGHTFALL_BONK_EVENT, SoundSource.PLAYERS, 1f, 1f);
                ParticleHandler.particleOutburstMap(world, 150, targetArea.getX(), targetArea.getY() + .1f, targetArea.getZ(), ParticleEvents.OBLITERATE_MAP, 1f);
            }
        }
    }

    private int getScaledCooldownSmash(ItemStack stack) {
        return Math.max(this.minCooldown, this.cooldown - WeaponUtil.getUpgradeLevel(stack) * this.reducedCooldownPerLvl);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.obliterate").withStyle(ChatFormatting.DARK_BLUE),
                Component.translatable("tooltip.soulsweapons.obliterate.description.1").withStyle(ChatFormatting.GRAY)
        );
    }
}
