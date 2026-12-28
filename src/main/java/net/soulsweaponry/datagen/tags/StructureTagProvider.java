package net.soulsweaponry.datagen.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.util.ModTags;

import java.util.concurrent.CompletableFuture;

public class StructureTagProvider extends FabricTagsProvider<Structure> {

    public StructureTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, Registries.STRUCTURE, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        this.tag(ModTags.Structures.CHAMPIONS_GRAVES)
                .addOptional(Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "champions_graves"));

        this.tag(ModTags.Structures.DECAYING_KINGDOM)
                .addOptional(Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "decaying_kingdom"));
    }
}
