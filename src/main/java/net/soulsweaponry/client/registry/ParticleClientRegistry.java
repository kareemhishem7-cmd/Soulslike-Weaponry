package net.soulsweaponry.client.registry;

import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.particle.FlameParticle;
import net.soulsweaponry.client.particles.CyanSweepAttackParticle;
import net.soulsweaponry.client.particles.factory.EchoSmokeFactory;
import net.soulsweaponry.client.particles.factory.SoulSparkFactory;
import net.soulsweaponry.registry.ParticleRegistry;

public class ParticleClientRegistry {
    
    public static void initClient() {
        ParticleProviderRegistry.getInstance().register(ParticleRegistry.PURPLE_FLAME, FlameParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(ParticleRegistry.NIGHTFALL_PARTICLE, FlameParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(ParticleRegistry.DAZZLING_PARTICLE, FlameParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(ParticleRegistry.DARK_STAR, FlameParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(ParticleRegistry.BLACK_FLAME, FlameParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(ParticleRegistry.SUN_PARTICLE, FlameParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(ParticleRegistry.MOONVEIL_PARTICLE, FlameParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(ParticleRegistry.BLUE_FLAME, FlameParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(ParticleRegistry.SOUL_SPARK, SoulSparkFactory::new);
        ParticleProviderRegistry.getInstance().register(ParticleRegistry.ECHO_SMOKE, EchoSmokeFactory::new);
        ParticleProviderRegistry.getInstance().register(ParticleRegistry.ECHO_SWEEP_ATTACK, CyanSweepAttackParticle.Factory::new);
    }
}
