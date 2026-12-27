package net.soulsweaponry.items.abilities.stoppedusing;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.entity.projectile.MoonlightProjectile;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;

public class ShootMoonlight implements IChargeToUse {

    private final int projectileAmount;
    private final float bonusProjectilesPerLvl;
    private final float speed;
    private final float damage;
    private final float bonusDamagePerLvl;

    public ShootMoonlight(int projectileAmount, float bonusProjectilesPerLvl, float speed, float damage, float bonusDamagePerLvl) {
        this.projectileAmount = projectileAmount;
        this.bonusProjectilesPerLvl = bonusProjectilesPerLvl;
        this.speed = speed;
        this.damage = damage;
        this.bonusDamagePerLvl = bonusDamagePerLvl;
    }

    @Override
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (user instanceof Player playerEntity) {
            if (ticksUsed >= 10) {
                stack.hurtAndBreak(3, playerEntity, WeaponUtil.getActiveHandSlot(playerEntity));
                this.shootMoonlightProjectiles(world, user, stack);
                world.playSound(null, user.blockPosition(), SoundRegistry.MOONLIGHT_BIG_EVENT, SoundSource.PLAYERS, 1f, 1f);
            }
        }
    }

    public void shootMoonlightProjectiles(Level world, LivingEntity user, ItemStack stack) {
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        for (int i = 0; i < this.getProjectileAmount(lvl); i++) {
            MoonlightProjectile entity = this.createMoonlightProjectile(world, user, stack, i, lvl);
            world.addFreshEntity(entity);
        }
    }

    public EntityType<? extends MoonlightProjectile> getMoonlightType() {
        return EntityRegistry.MOONLIGHT_BIG_ENTITY_TYPE;
    }

    public MoonlightProjectile createMoonlightProjectile(Level world, LivingEntity user, ItemStack stack, int projectileNr, int lvl) {
        float stepDegrees = 5.0F;
        MoonlightProjectile entity = new MoonlightProjectile(this.getMoonlightType(), world, user, stack);
        entity.setAgeAndPoints(30, 150, (byte) 4);
        float yawOffset = getYawOffsetForIndex(projectileNr, stepDegrees);
        entity.shootFromRotation(user, user.getXRot(), user.getYRot() + yawOffset, 0.0F, this.speed, 1.0F);
        entity.setBaseDamage(this.damage + this.bonusDamagePerLvl * lvl);
        return entity;
    }

    public int getProjectileAmount(int lvl) {
        return (int) (this.projectileAmount + this.bonusProjectilesPerLvl * lvl);
    }

    private float getYawOffsetForIndex(int index, float stepDegrees) {
        if (index == 0) {
            return 0f;
        }
        int pair = (index + 1) / 2;
        boolean isLeft = (index % 2 == 1);
        float offset = pair * stepDegrees;
        return isLeft ? -offset : offset;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.translatable("tooltip.soulsweapons.moonlight").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.soulsweapons.moonlight.1",
                this.getProjectileAmount(WeaponUtil.getUpgradeLevel(stack))).withStyle(ChatFormatting.GRAY));
        return tooltip;
    }
}
