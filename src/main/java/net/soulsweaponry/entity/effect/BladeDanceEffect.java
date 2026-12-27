package net.soulsweaponry.entity.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.items.abilities.posthit.BladeDance;
import net.soulsweaponry.registry.EffectRegistry;

import java.util.Optional;

public class BladeDanceEffect extends MobEffect {

    public BladeDanceEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xa8ffff);
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        super.onEffectStarted(entity, amplifier);
        ItemStack mainHandStack = entity.getMainHandItem();
        if (mainHandStack.getItem() instanceof IHasAbilities hasAbilities) {
            Optional<BladeDance> op = hasAbilities.findAbility(BladeDance.class);
            if (op.isPresent()) {
                BladeDance bladeDance = op.get();
                bladeDance.updateBladeDanceItem(mainHandStack, amplifier);
                if (amplifier >= bladeDance.maxBladeDanceAmp() && !entity.hasEffect(EffectRegistry.COOLDOWN)) {
                    bladeDance.onMaxStacksEffects().accept(entity, mainHandStack);
                    entity.addEffect(new MobEffectInstance(EffectRegistry.COOLDOWN,
                            bladeDance.totalMaxStacksEffectCooldown(mainHandStack), 0));
                }
            }
        }
    }

    @Override
    public void onMobRemoved(LivingEntity entity, int amplifier, Entity.RemovalReason reason) {
        super.onMobRemoved(entity, amplifier, reason);
        ItemStack mainHandStack = entity.getMainHandItem();
        if (mainHandStack.getItem() instanceof IHasAbilities hasAbilities) {
            Optional<BladeDance> op = hasAbilities.findAbility(BladeDance.class);
            if (op.isPresent()) {
                BladeDance bladeDance = op.get();
                bladeDance.resetBladeDanceItem(mainHandStack);
            }
        }
    }
}
