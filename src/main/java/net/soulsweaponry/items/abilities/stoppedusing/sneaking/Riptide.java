package net.soulsweaponry.items.abilities.stoppedusing.sneaking;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;

/**
 * Launches the player when stopped using in offhand.
 * @param launchPower
 * @param bonusPowerPerLvl
 * @param collisionDamage
 * @param calculatedFallDuration
 * @param calculatedFallAmp used as the base damage for the ground detonation (Meteor Strike)
 * @param minCooldown
 * @param cooldown
 * @param reducedCooldownPerLvl
 */
public record Riptide(
        float launchPower, float bonusPowerPerLvl, float collisionDamage,
        int calculatedFallDuration, int calculatedFallAmp, float bonusAmpPerLvl,
        int minCooldown, int cooldown, int reducedCooldownPerLvl,
        Condition<Level, LivingEntity> shouldApplyCooldown
) implements ISneakChargeToUse {

    public static final Condition<Level, LivingEntity> ALWAYS_COOLDOWN = Condition.of(Component.literal(""), ((world, user) -> true));
    public static final Condition<Level, LivingEntity> RAINING = Condition.of(Component.translatable("tooltip.soulsweapons.riptide.raining"), (world, user) -> !world.isClientSide() && !world.isRaining());

    @Override
    public void sneakingOnStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (user instanceof Player playerEntity) {
            if (ticksUsed >= 10) {
                int level = WeaponUtil.getUpgradeLevel(stack);
                WeaponUtil.launchTarget(user, this.launchPower + level * this.bonusPowerPerLvl, false);
                playerEntity.startAutoSpinAttack(20, this.collisionDamage, stack);
                world.playSound(null, playerEntity, SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
                if (playerEntity.onGround()) {
                    playerEntity.move(MoverType.SELF, new Vec3(0.0D, 1.1999999284744263D, 0.0D));
                }
                if (this.calculatedFallDuration > 0) {
                    //NOTE: Ground Smash method is in parent class DetonateGroundItem
                    user.addEffect(new MobEffectInstance(EffectRegistry.CALCULATED_FALL, this.calculatedFallDuration, (int) (this.calculatedFallAmp + this.bonusAmpPerLvl * level)));
                }
                if (this.shouldApplyCooldown.test(world, user)) {
                    this.applyItemCooldown(stack.getItem(), playerEntity, Math.max(this.minCooldown, this.cooldown - level * this.reducedCooldownPerLvl));
                }
                stack.hurtAndBreak(3, playerEntity, WeaponUtil.getActiveHandSlot(playerEntity));
            }
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.translatable("tooltip.soulsweapons.riptide").withStyle(ChatFormatting.DARK_AQUA));
        tooltip.add(Component.translatable("tooltip.soulsweapons.riptide.1").withStyle(ChatFormatting.GRAY));
        if (this.calculatedFallAmp > 0) {
            tooltip.add(Component.translatable("tooltip.soulsweapons.riptide.2").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.soulsweapons.riptide.3").withStyle(ChatFormatting.GRAY));
        }
        if (!Objects.equals(this.shouldApplyCooldown.label().tryCollapseToString(), "")) {
            tooltip.add(Component.translatable("tooltip.soulsweapons.riptide.4").append(this.shouldApplyCooldown.label()).withStyle(ChatFormatting.GRAY));
        }
        return tooltip;
    }

    public interface Condition<C, R> extends BiPredicate<C, R> {
        Component label();

        static <C, R> Condition<C, R> of(Component label, BiPredicate<C, R> pred) {

            return new Condition<>() {

                @Override public Component label() {
                    return label;
                }

                @Override public boolean test(C ctx, R ctx2) {
                    return pred.test(ctx, ctx2);
                }
            };
        }
    }
}
