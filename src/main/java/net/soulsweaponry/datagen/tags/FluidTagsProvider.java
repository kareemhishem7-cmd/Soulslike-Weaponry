package net.soulsweaponry.datagen.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.FluidTags;
import net.soulsweaponry.registry.FluidRegistry;

import java.util.concurrent.CompletableFuture;

public class FluidTagsProvider extends FabricTagsProvider.FluidTagsProvider {

    public FluidTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
        super(output, completableFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        this.tag(FluidTags.WATER)
                .add(FluidRegistry.STILL_PURIFIED_BLOOD)
                .add(FluidRegistry.FLOWING_PURIFIED_BLOOD);
    }
}
