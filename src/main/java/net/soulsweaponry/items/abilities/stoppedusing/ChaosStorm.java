package net.soulsweaponry.items.abilities.stoppedusing;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.entity.projectile.noclip.DamagingWarmupEntityEvents;
import net.soulsweaponry.entity.projectile.noclip.FlamePillar;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;

public record ChaosStorm(
        float baseDamage, float bonusDamagePerLvl, int fireResistanceDuration,
        int pillarRange, int pillarAmount, int bonusPillarsPerLvl, float pillarSize,
        int minCooldown, int cooldown, int reducedCooldownPerLvl
) implements IChargeToUse {

    @Override
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (user instanceof Player player && !this.isCoolingDown(player, stack)) {
            if (ticksUsed >= 10) {
                stack.hurtAndBreak(1, player, WeaponUtil.getActiveHandSlot(player));
                this.summonFlamePillars(world, stack, user);
                this.applyItemCooldown(stack.getItem(), player, this.getScaledCooldown(stack));
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, this.fireResistanceDuration, 0));
            }
        }
    }

    private int getScaledCooldown(ItemStack stack) {
        return Math.max(this.minCooldown, this.cooldown - this.reducedCooldownPerLvl * WeaponUtil.getUpgradeLevel(stack));
    }

    public void summonFlamePillars(Level world, ItemStack stack, LivingEntity user) {
        if (!world.isClientSide()) {
            int i = 0;
            List<BlockPos> list = new ArrayList<>();
            list.add(new BlockPos(0, 0, 0));
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            while (i < this.pillarAmount + this.bonusPillarsPerLvl * lvl) {
                int x = user.getBlockX() + user.getRandom().nextInt(this.pillarRange) - this.pillarRange / 2;
                int y = user.getBlockY();
                int z = user.getBlockZ() + user.getRandom().nextInt(this.pillarRange) - this.pillarAmount / 2;
                BlockPos pos = new BlockPos(x, y, z);
                for (BlockPos listPos : list) {
                    if (listPos != pos) {
                        FlamePillar pillar = new FlamePillar(world, user, this.pillarSize, i * 2, DamagingWarmupEntityEvents.SPAWN_FIRE);
                        pillar.setBaseDamage(this.baseDamage + lvl * this.bonusDamagePerLvl);
                        pillar.setPosRaw(x, y, z);
                        world.addFreshEntity(pillar);
                        i++;
                    }
                }
            }
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.chaos_storm").withStyle(ChatFormatting.RED),
                Component.translatable("tooltip.soulsweapons.chaos_storm.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.chaos_storm.2").withStyle(ChatFormatting.GRAY)
        );
    }
}
