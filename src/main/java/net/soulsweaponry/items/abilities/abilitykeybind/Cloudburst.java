package net.soulsweaponry.items.abilities.abilitykeybind;

import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.entity.projectile.arrow.ChargedArrow;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record Cloudburst(
        float damage, float damagePerLvl, float velocity, float velocityPerLvl,
        int speedDuration, float speedDurationPerLvl, int speedAmp, float speedAmpPerLvl,
        int minCooldown, int cooldown, int reducedCooldownPerLvl
) implements IKeybindAbility {

    @Override
    public void useKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        if (!this.hasCooldownEffect(player)) {
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            if (!player.isCreative()) {
                int cooldown = Math.max(this.minCooldown, this.cooldown - lvl * this.reducedCooldownPerLvl);
                player.addEffect(new MobEffectInstance(EffectRegistry.COOLDOWN, cooldown, 0));
            }
            ItemStack arrowStack = player.getProjectile(stack);
            if (arrowStack.isEmpty()) {
                arrowStack = new ItemStack(Items.ARROW);
            }
            if (player.getLastHurtMob() != null && !player.getLastHurtMob().isAlliedTo(player) && !player.getLastHurtMob().equals(player)) {
                LivingEntity target = player.getLastHurtMob();
                double x = target.getX() - player.getX();
                double y = target.getEyeY() - player.getY(1f);
                double z = target.getZ() - player.getZ();
                this.shootArrow(world, stack, arrowStack, player, new Vec3(x, y, z));
            } else {
                this.shootArrow(world, stack, arrowStack, player, null);
            }
        }
    }

    public void shootArrow(ServerLevel world, ItemStack stack, ItemStack arrowStack, Player player, @Nullable Vec3 currentTargetPos) {
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        float velocity = this.velocity + this.velocityPerLvl * lvl;
        double damage = (this.damage + this.damagePerLvl * lvl) / velocity;
        ChargedArrow chargedArrow = new ChargedArrow(world, player, arrowStack, stack, true);
        chargedArrow.setPosRaw(player.getX(), player.getY() + 1.5F, player.getZ());
        if (currentTargetPos != null) {
            chargedArrow.shoot(currentTargetPos.x(), currentTargetPos.y(), currentTargetPos.z(), velocity, 1f);
        } else {
            chargedArrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, velocity, 1.0F);
        }
        chargedArrow.setCritArrow(true);
        chargedArrow.setBaseDamage(damage);
        chargedArrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        world.addFreshEntity(chargedArrow);

        stack.hurtAndBreak(1, player, WeaponUtil.getActiveHandSlot(player));
        world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.0F / (world.getRandom().nextFloat() * 0.4F + 1.2F) + 0.5F);
        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, (int) (this.speedDuration + this.speedDurationPerLvl * lvl), (int) (this.speedAmp + this.speedAmpPerLvl * lvl)));
    }

    @Override
    public void useKeybindAbilityClient(ClientLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        if (!this.hasCooldownEffect(player)) {
            WeaponUtil.launchTarget(player, 2f, false);
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.cloudburst").withStyle(ChatFormatting.AQUA),
                Component.translatable("tooltip.soulsweapons.cloudburst.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.cloudburst.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.cloudburst.3").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.cloudburst.4").withStyle(ChatFormatting.DARK_GRAY)
        );
    }
}
