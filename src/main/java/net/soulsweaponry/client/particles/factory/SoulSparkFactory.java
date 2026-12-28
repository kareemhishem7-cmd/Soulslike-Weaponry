package net.soulsweaponry.client.particles.factory;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.soulsweaponry.client.particles.FadingParticle;

@Environment(EnvType.CLIENT)
public class SoulSparkFactory implements ParticleProvider<SimpleParticleType> {

    private final SpriteSet spriteProvider;

    public SoulSparkFactory(SpriteSet spriteProvider) {
        this.spriteProvider = spriteProvider;
    }

    @Override
    public Particle createParticle(SimpleParticleType defaultParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i, RandomSource random) {
        FadingParticle particle = new FadingParticle(clientWorld, d, e, f, 0.0, 0.0, 0.0, this.spriteProvider);
        particle.setColor(1.0F, 0.9F, 1.0F);
        particle.setParticleSpeed(g * 0.25, h * 0.25, i * 0.25);
        particle.setLifetime(random.nextInt(6) + 2);
        return particle;
    }
}
