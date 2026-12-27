package net.soulsweaponry.blocks.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.soulsweaponry.registry.BlockRegistry;

public class CrimsonObsidianBlockEntity extends BlockEntity {

    private int bloodCount = 0;

    public CrimsonObsidianBlockEntity(BlockPos pos, BlockState state) {
        super(BlockRegistry.CRIMSON_OBSIDIAN_BLOCK_ENTITY, pos, state);
    }

    public void increaseBloodCount() {
        this.bloodCount++;
        this.setChanged();
    }

    public int getBloodCount() {
        return this.bloodCount;
    }

    public boolean dripBlood() {
        if (this.bloodCount - 5 > 0) {
            this.bloodCount -= 5;
            return true;
        }
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        super.saveAdditional(nbt, registryLookup);
        nbt.putInt("BloodCount", this.bloodCount);
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        super.loadAdditional(nbt, registryLookup);
        if (nbt.contains("BloodCount")) {
            this.bloodCount = nbt.getInt("BloodCount");
        }
    }
}
