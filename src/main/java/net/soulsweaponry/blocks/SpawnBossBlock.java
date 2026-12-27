package net.soulsweaponry.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.soulsweaponry.items.abilities.IConfigDisable;
import net.soulsweaponry.registry.SoundRegistry;

public abstract class SpawnBossBlock extends Block implements IConfigDisable {

    public SpawnBossBlock(Properties settings) {
        super(settings);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (spawnBoss(world, pos, player, itemStack)) {
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.FAIL;
    }

    public abstract boolean spawnBoss(Level world, BlockPos pos, Player player, ItemStack itemStack);

    /**
     * Initiate the spawning of the entity. Call this inside {@link #spawnBoss(Level, BlockPos, Player, ItemStack)}
     * at the end of the manual initialization of the custom entities to spawn to set the position, play sound,
     * remove the block and spawn the boss.
     */
    public boolean spawnEntity(Level world, BlockPos pos, Player player, LivingEntity boss, boolean disableSpawn, ItemStack consumableItem, boolean consumeItem) {
        if (disableSpawn) {
            this.notifyDisabledBossRespawning(player);
            return false;
        }
        boss.setPosRaw(pos.getX(), pos.getY() + 0.1f, pos.getZ());
        world.playSound(null, pos, SoundRegistry.NIGHTFALL_SPAWN_EVENT, SoundSource.HOSTILE, 1f, 1f);
        world.addFreshEntity(boss);
        world.removeBlock(pos, false);
        if (!player.getAbilities().instabuild && consumeItem) {
            consumableItem.shrink(1);
        }
        return true;
    }

    // Handled through #spawnEntity by checking config line for each boss instead of just the block
    @Override
    public boolean isDisabled(ItemStack stack) {
        return false;
    }
}
