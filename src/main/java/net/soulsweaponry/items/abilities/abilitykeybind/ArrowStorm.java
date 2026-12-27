package net.soulsweaponry.items.abilities.abilitykeybind;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.entity.projectile.noclip.ArrowStormEntity;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Send out a cloud spawning tons of Moonlight Arrows. The damage is divided by the velocityFix to accurately
 * set the resulting total damage (since bonus damage is done based on arrow velocity).
 */
public record ArrowStorm(
        float projectileDamage, float bonusDamagePerLvl,
        int minCooldown, int cooldown, int reducedCooldownPerLvl
) implements IKeybindAbility {

    @Override
    public void useKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        if (!this.isCoolingDown(player, stack)) {
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            float damage = this.projectileDamage + this.bonusDamagePerLvl * lvl;
            ArrowStormEntity entity = new ArrowStormEntity(EntityRegistry.ARROW_STORM_ENTITY, world);
            entity.setPosRaw(player.getX(), player.getY() + 4.5F, player.getZ());
            entity.shootFromRotation(player, 0, player.getYRot(), 0.0F, 1f, 1.0F);
            entity.setOwner(player);
            entity.setBaseDamage(damage);
            entity.setMaxArrowAge(40);
            world.addFreshEntity(entity);

            this.applyItemCooldown(stack, player, Math.max(this.minCooldown, this.cooldown - lvl * this.reducedCooldownPerLvl));
            stack.hurtAndBreak(3, player, WeaponUtil.getActiveHandSlot(player));
            world.playSound(null, player.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.PLAYERS, 1f, 1f);
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.arrow_storm").withStyle(ChatFormatting.DARK_PURPLE),
                Component.translatable("tooltip.soulsweapons.arrow_storm.1").withStyle(ChatFormatting.GRAY)
        );
    }
}
