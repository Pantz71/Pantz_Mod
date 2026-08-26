package pantz.mod.core.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import pantz.mod.client.particle.EndSparkleParticle;
import pantz.mod.client.particle.FeatherParticle;
import pantz.mod.client.particle.FluidDropParticle;
import pantz.mod.common.utils.FluidParticleOptions;
import pantz.mod.core.PantzMod;

public class PMParticleTypes {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, PantzMod.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> END_SPARKLE = registerSimpleParticleType(false, "end_sparkle");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FEATHER = registerSimpleParticleType(false, "feather");
    public static final DeferredHolder<ParticleType<?>, ParticleType<FluidParticleOptions>> FLUID_DROP = PARTICLE_TYPES.register("fluid_drop",
            () -> new ParticleType<>(false) {
                @Override
                public MapCodec<FluidParticleOptions> codec() {
                    return FluidParticleOptions.CODEC;
                }

                @Override
                public StreamCodec<? super RegistryFriendlyByteBuf, FluidParticleOptions> streamCodec() {
                    return FluidParticleOptions.STREAM_CODEC;
                }
            });
    private static DeferredHolder<ParticleType<?>, SimpleParticleType> registerSimpleParticleType(boolean alwaysShow, String name) {
        return PARTICLE_TYPES.register(name, () -> new SimpleParticleType(alwaysShow));
    }

    @EventBusSubscriber(modid = PantzMod.MOD_ID, value = Dist.CLIENT)
    public static class RegisterParticles {
        @SubscribeEvent
        public static void registerParticleTypes(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(END_SPARKLE.get(), EndSparkleParticle.Provider::new);
            event.registerSpriteSet(FEATHER.get(), FeatherParticle.Provider::new);
            event.registerSpriteSet(FLUID_DROP.get(), FluidDropParticle.Provider::new);

        }
    }
}
