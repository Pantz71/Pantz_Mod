package pantz.mod.common.utils;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.material.Fluid;
import pantz.mod.core.registry.PMParticleTypes;

public record FluidParticleOptions(Fluid fluid) implements ParticleOptions {

    public static final MapCodec<FluidParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    BuiltInRegistries.FLUID.byNameCodec().fieldOf("fluid").forGetter(FluidParticleOptions::fluid)
            ).apply(instance, FluidParticleOptions::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidParticleOptions> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(net.minecraft.core.registries.Registries.FLUID), FluidParticleOptions::fluid,
            FluidParticleOptions::new
    );

    @Override
    public ParticleType<FluidParticleOptions> getType() {
        return PMParticleTypes.FLUID_DROP.get();
    }
}
