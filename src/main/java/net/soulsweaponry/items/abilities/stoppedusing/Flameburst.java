package net.soulsweaponry.items.abilities.stoppedusing;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.entity.projectile.noclip.DamagingWarmupEntityEvents;
import net.soulsweaponry.entity.projectile.noclip.FlamePillar;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record Flameburst(float moltenMetalBaseRadius, float moltenMetalRadiusPerLvl,
                         float moltenMetalBaseDamage, float moltenMetalDamagePerLvl,
                         int flamePillarAmount, float spacingModifier,
                         float flamePillarBaseRadius, float flamePillarRadiusPerLvl,
                         float flamePillarBaseDamage, float flamePillarDamagePerLvl,
                         int minCooldown, int cooldown, int reducedCooldownPerLvl
) implements IChargeToUse {

    @Override
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (user instanceof Player player) {
            if (ticksUsed >= 10) {
                if (!world.isClientSide()) {
                    int level = WeaponUtil.getUpgradeLevel(stack);
                    float radius = this.moltenMetalBaseRadius + this.moltenMetalRadiusPerLvl * level;
                    float damage = this.moltenMetalBaseDamage + this.moltenMetalDamagePerLvl * level;
                    WeaponUtil.doConsumerOnLine(world, user.getYRot() + 90, user.position(), 4, this.flamePillarAmount, this.spacingModifier,
                            (Vec3 position, Integer warmup, Float yaw) -> {
                                FlamePillar pillar = new FlamePillar(world, user, this.flamePillarBaseRadius + this.flamePillarRadiusPerLvl * level, warmup, DamagingWarmupEntityEvents.SPAWN_MOLTEN_METAL);
                                pillar.setYRot(yaw);
                                pillar.setOtherAttributes(new DamagingWarmupEntityEvents.OtherAttributes(damage, radius));
                                pillar.setBaseDamage(this.flamePillarBaseDamage + this.flamePillarDamagePerLvl * level);
                                pillar.setPosRaw(position.x(), position.y(), position.z());
                                world.addFreshEntity(pillar);
                            }
                    );
                    this.applyItemCooldown(stack.getItem(), player, Math.max(this.minCooldown, this.cooldown - WeaponUtil.getUpgradeLevel(stack) * this.reducedCooldownPerLvl));
                }
            }
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.flameburst").withStyle(ChatFormatting.RED),
                Component.translatable("tooltip.soulsweapons.flameburst.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.flameburst.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.flameburst.3").withStyle(ChatFormatting.GRAY)
        );
    }
}
