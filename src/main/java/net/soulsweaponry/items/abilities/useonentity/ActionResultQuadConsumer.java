package net.soulsweaponry.items.abilities.useonentity;

import net.minecraft.world.InteractionResult;

@FunctionalInterface
public interface ActionResultQuadConsumer<A, B, C, D> {

    InteractionResult accept(A a, B b, C c, D d);
}
