package net.soulsweaponry.items.abilities.use;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.soulsweaponry.entitydata.UmbralTrespassData;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record UmbralTrespass(float baseDamage, float bonusDamagePerLvl, float bonusEnchantDamageModifier,
                             int minCooldown, int cooldown, int reducedCooldownPerLvl,
                             float healMod, int ticksBeforeDismount, double maxHealthBonusDamage, float maxRange) implements IAbility {

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand, ItemStack stack) {
        if (user.hasEffect(EffectRegistry.COOLDOWN)) {
            this.notifyCooldown(user);
            return InteractionResultHolder.fail(stack);
        }
        if (user.getLastHurtMob() != null && user.distanceToSqr(user.getLastHurtMob()) < this.maxRange && world instanceof ServerLevel serverWorld) {
            LivingEntity target = user.getLastHurtMob();
            if (user.startRiding(target, true)) {
                int lvl = WeaponUtil.getUpgradeLevel(stack);
                if (!UmbralTrespassData.shouldDamageRiding(user)) {
                    UmbralTrespassData.setShouldDamageRiding(user, true);
                    UmbralTrespassData.setOtherStats(user, this.baseDamage + lvl * this.bonusDamagePerLvl
                                    + this.bonusEnchantDamageModifier * EnchantmentHelper.modifyDamage(
                                            serverWorld, stack, target, user.damageSources().playerAttack(user), 0),
                            Math.max(this.minCooldown, this.cooldown - lvl * this.reducedCooldownPerLvl), this.healMod, this.maxHealthBonusDamage);
                    user.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, this.ticksBeforeDismount, 0));
                    user.addEffect(new MobEffectInstance(EffectRegistry.GHOSTLY, this.ticksBeforeDismount, 0));
                }
                world.playSound(null, user.blockPosition(), SoundRegistry.UMBRAL_TRESPASS_EVENT, SoundSource.PLAYERS, 0.8f, 1f);
                ParticleHandler.particleOutburstMap(world, 150, user.getX(), user.getEyeY(), user.getZ(), ParticleEvents.SOUL_FLAME_SMALL_OUTBURST_MAP, 1f);
                return InteractionResultHolder.success(stack);
            }
        }
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.umbral_trespass").withStyle(ChatFormatting.DARK_RED),
                Component.translatable("tooltip.soulsweapons.umbral_trespass_description_1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.umbral_trespass_description_2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.umbral_trespass_description_3").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.umbral_trespass_description_4").withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.umbral_trespass_description_5").withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.umbral_trespass_description_6").withStyle(ChatFormatting.DARK_GRAY)
        );
    }
}
