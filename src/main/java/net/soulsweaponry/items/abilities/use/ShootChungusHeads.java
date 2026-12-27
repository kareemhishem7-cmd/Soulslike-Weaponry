package net.soulsweaponry.items.abilities.use;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public record ShootChungusHeads(double speed, int ticksBeforeExplode, int cooldown) implements IAbility {

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand, ItemStack stack) {
        PrimedTnt tnt = EntityRegistry.CHUNGUS_HEAD.create(world);
        assert tnt != null;
        tnt.setPosRaw(user.getX(), user.getEyeY() - 0.4f, user.getZ());
        tnt.noPhysics = true;
        Vec3 look = user.getViewVector(1.0F);
        double speed = this.speed;
        tnt.setDeltaMovement(look.x * speed, look.y * speed, look.z * speed);
        tnt.setXRot(user.getXRot());
        tnt.setYRot(user.getYRot());
        tnt.setFuse(this.ticksBeforeExplode);
        tnt.setNoGravity(true);
        world.addFreshEntity(tnt);
        this.applyItemCooldown(stack.getItem(), user, this.cooldown);
        stack.hurtAndBreak(3, user, WeaponUtil.getActiveHandSlot(user));
        return InteractionResultHolder.success(stack);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.chungus_explosion").withStyle(ChatFormatting.LIGHT_PURPLE),
                Component.translatable("tooltip.soulsweapons.chungus_explosion.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.chungus_explosion.2", this.ticksBeforeExplode).withStyle(ChatFormatting.GRAY)
        );
    }
}
