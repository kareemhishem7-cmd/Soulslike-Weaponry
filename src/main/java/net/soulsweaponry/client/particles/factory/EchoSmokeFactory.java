package net.soulsweaponry.client.particles.factory;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.soulsweaponry.client.particles.CyanTintedParticle;

public class EchoSmokeFactory implements ParticleProvider<SimpleParticleType> {

    private final SpriteSet spriteProvider;

    public EchoSmokeFactory(SpriteSet spriteProvider) {
        this.spriteProvider = spriteProvider;
    }

    @Override
    public Particle createParticle(SimpleParticleType defaultParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i, RandomSource random) {
        return new CyanTintedParticle(clientWorld, d, e, f, g, h, i, 1.0F, this.spriteProvider);
    }
}
