package net.soulsweaponry.items.abilities.abilitykeybind;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.entity.projectile.noclip.NightsEdge;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record NightsEdgeAbility(
        int rippleAmount, float bonusRipplesPerLvl,
        float rippleDamage, float rippleBonusDmgPerLvl,
        int lineAmount, float bonusLineAmountPerLvl,
        float lineDamage, float lineBonusDmgPerLvl,
        int minCooldown, int cooldown, int reducedCooldownPerLvl
) implements IKeybindAbility {

    @Override
    public void useKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        if (!this.isCoolingDown(player, stack)) {
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            double verticalSearch = 3.0;
            int ripples = (int) (this.rippleAmount + this.bonusRipplesPerLvl * lvl);
            Vec2 radii = new Vec2(1.5f, 1.75f);
            float ringYaw = player.getYRot() + 90f;
            float damage = this.rippleDamage + this.rippleBonusDmgPerLvl * lvl;
            WeaponUtil.doConsumerOnCircle(world, ringYaw, player.position(), verticalSearch, ripples, radii, (position, warmup, yawDeg) -> this.spawnNightsEdge(world, player, position, warmup, yawDeg, damage));
            this.applyItemCooldown(stack, player, this.getScaledCooldown(stack));
            stack.hurtAndBreak(1, player, WeaponUtil.getActiveHandSlot(player));
        }
    }

    @Override
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {
        if (user instanceof Player player && !this.isCoolingDown(player, stack)) {
            if (ticksUsed >= 10) {
                int lvl = WeaponUtil.getUpgradeLevel(stack);
                int lineAmount = (int) (this.lineAmount + this.bonusLineAmountPerLvl * lvl);
                float damage = this.lineDamage + this.lineBonusDmgPerLvl * lvl;
                stack.hurtAndBreak(1, player, WeaponUtil.getActiveHandSlot(player));
                WeaponUtil.doConsumerOnLine(world, player.getYRot() + 90, player.position(), 4, lineAmount, 1.25f,
                        (Vec3 position, Integer warmup, Float yaw) -> this.spawnNightsEdge(world, player, position, warmup, yaw, damage));
                this.applyItemCooldown(stack, player, this.getScaledCooldown(stack));
            }
        }
    }

    public void spawnNightsEdge(Level world, LivingEntity user, Vec3 position, int warmup, float yaw, float damage) {
        NightsEdge edge = new NightsEdge(EntityRegistry.NIGHTS_EDGE, world);
        edge.setOwner(user);
        edge.setDamage(damage);
        edge.setWarmup(warmup);
        edge.setYRot(yaw);
        edge.setPosRaw(position.x, position.y, position.z);
        world.addFreshEntity(edge);
    }

    private int getScaledCooldown(ItemStack stack) {
        return (int) Math.max(this.minCooldown, (float) this.cooldown - WeaponUtil.getUpgradeLevel(stack) * this.reducedCooldownPerLvl);
    }

    @Override
    public boolean isChargeToUse() {
        return true;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.nights_edge").withStyle(ChatFormatting.DARK_PURPLE),
                Component.translatable("tooltip.soulsweapons.nights_edge.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.nights_edge.2").withStyle(ChatFormatting.GRAY)
        );
    }
}
