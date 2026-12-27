package net.soulsweaponry.datagen.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.FluidTags;
import net.soulsweaponry.registry.FluidRegistry;

import java.util.concurrent.CompletableFuture;

public class FluidTagsProvider extends FabricTagProvider.FluidTagProvider {

    public FluidTagsProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
        super(output, completableFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        this.tag(FluidTags.WATER)
                .add(FluidRegistry.STILL_PURIFIED_BLOOD)
                .add(FluidRegistry.FLOWING_PURIFIED_BLOOD);
    }
}
