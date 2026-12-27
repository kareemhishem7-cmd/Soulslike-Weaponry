package net.soulsweaponry.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BottleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.registry.FluidRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BottleItem.class)
public class GlassBottleMixin {

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    public void interceptUse(Level world, Player user, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> info) {
        BlockHitResult blockHitResult = raycast(world, user);
        ItemStack itemStack = user.getItemInHand(hand);
        BlockPos blockPos = blockHitResult.getBlockPos();
        FluidState fluid = world.getFluidState(blockPos);
        if (!world.mayInteract(user, blockPos) || fluid.is(FluidRegistry.FLOWING_PURIFIED_BLOOD)) {
            info.setReturnValue(InteractionResultHolder.pass(itemStack));
            info.cancel();
        }
        if (fluid.is(FluidRegistry.STILL_PURIFIED_BLOOD)) {
            world.playSound(user, user.getX(), user.getY(), user.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);
            world.gameEvent(user, GameEvent.FLUID_PICKUP, blockPos);
            world.setBlockAndUpdate(blockPos, Blocks.AIR.defaultBlockState());
            info.setReturnValue(InteractionResultHolder.sidedSuccess(this.fill(itemStack, user, PotionContents.createItemStack(Items.POTION, Potions.HEALING)), world.isClientSide()));
            info.cancel();
        }
    }

    @Unique
    private ItemStack fill(ItemStack stack, Player player, ItemStack outputStack) {
        player.awardStat(Stats.ITEM_USED.get((BottleItem)(Object)this));
        return ItemUtils.createFilledResult(stack, player, outputStack);
    }

    @Unique
    private static BlockHitResult raycast(Level world, Player player) {
        float f = player.getXRot();
        float g = player.getYRot();
        Vec3 vec3d = player.getEyePosition();
        float h = Mth.cos(-g * (float) (Math.PI / 180.0) - (float) Math.PI);
        float i = Mth.sin(-g * (float) (Math.PI / 180.0) - (float) Math.PI);
        float j = -Mth.cos(-f * (float) (Math.PI / 180.0));
        float k = Mth.sin(-f * (float) (Math.PI / 180.0));
        float l = i * j;
        float n = h * j;
        Vec3 vec3d2 = vec3d.add((double)l * 5.0, (double)k * 5.0, (double)n * 5.0);
        return world.clip(new ClipContext(vec3d, vec3d2, ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, player));
    }
}
