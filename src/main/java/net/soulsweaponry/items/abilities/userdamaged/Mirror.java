package net.soulsweaponry.items.abilities.userdamaged;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record Mirror(
        float percentHealthThreshold, float increasedThresholdPerLvl
) implements IAbility {

    @Override
    public boolean onUserDamaged(DamageSource source, float amount, ItemStack stack, LivingEntity user) {
        if (user.getHealth() <= user.getMaxHealth() * this.getThreshold(WeaponUtil.getUpgradeLevel(stack))
                && (source.is(DamageTypeTags.IS_PROJECTILE) || source.getDirectEntity() instanceof Projectile)) {
            Entity entity = source.getDirectEntity();
            if (entity != null) {
                Vec3 playerPos = user.position();
                Vec3 projectilePos = entity.position();
                Vec3 projectileMotion = entity.getDeltaMovement();
                Vec3 reflectionVector = this.calculateReflectionVector(playerPos, projectilePos, projectileMotion);
                // Reflect the projectile back
                entity.setDeltaMovement(reflectionVector);
            }
            return false;
        }
        return true;
    }

    private Vec3 calculateReflectionVector(Vec3 playerPos, Vec3 projectilePos, Vec3 projectileMotion) {
        Vec3 vectorToPlayer = playerPos.subtract(projectilePos).normalize();
        return projectileMotion.subtract(vectorToPlayer.scale(projectileMotion.dot(vectorToPlayer) * 2.0D));
    }

    public float getThreshold(int lvl) {
        return this.percentHealthThreshold + this.increasedThresholdPerLvl * lvl;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        MutableComponent trigger = Component.nullToEmpty(String.format("%.0f", this.getThreshold(WeaponUtil.getUpgradeLevel(stack)) * 100) + "%").copy().withStyle(ChatFormatting.RED);
        return List.of(
                Component.translatable("tooltip.soulsweapons.mirror").withStyle(ChatFormatting.DARK_PURPLE),
                Component.translatable("tooltip.soulsweapons.mirror.1", trigger).withStyle(ChatFormatting.GRAY)
        );
    }
}
