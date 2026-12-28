package net.soulsweaponry.datagen.models;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.world.item.Item;
import net.soulsweaponry.mixin.ModelInvoker;

import java.util.HashMap;

public class ModelProvider extends FabricModelProvider {

    //TODO remove or start using for regular item models
    public static HashMap<Item, ModelTemplate> ITEMS = new HashMap<>();
    public static ModelTemplate SPAWN_EGG = ModelInvoker.invokeItemModelBuilder("template_spawn_egg");

    public ModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockStateModelGenerator) {

    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerator) {
        /*for (Item item : ITEMS.keySet()) {
            itemModelGenerator.register(item, ITEMS.get(item));
        }*/
    }
}
