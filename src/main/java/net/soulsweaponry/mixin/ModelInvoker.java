package net.soulsweaponry.mixin;

import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ModelTemplates.class)
public interface ModelInvoker {

    @Invoker("item")
    static ModelTemplate invokeItemModelBuilder(String parent, TextureSlot... requiredTextureKeys) {
        throw new AssertionError();
    }
}
