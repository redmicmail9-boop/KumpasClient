package dev.kumpas.seed;

import dev.kumpas.Kumpas;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

import java.lang.reflect.*;

/**
 * Overworld biyom örnekleyici. Tek oyunculuda sunucu dünyasını, çok oyunculuda vanilla kayıtlarını kullanır.
 * 26.3'te imzaları değişen fabrika metotları yansıma ile parametre tipine göre çağrılır.
 */
public final class BiomeSampler {
    private final BiomeResolver resolver;

    private BiomeSampler(BiomeResolver resolver) {
        this.resolver = resolver;
    }

    public static BiomeSampler create(Minecraft mc, long seed) {
        try {
            if (mc.getSingleplayerServer() != null) {
                return new BiomeSampler(mc.getSingleplayerServer().overworld().uncachedBiomeResolver());
            }
            HolderLookup.Provider vanilla = VanillaRegistries.createWorldLookup();
            var preset = vanilla.lookupOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST)
                    .getOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD);
            BiomeSource source = MultiNoiseBiomeSource.createFromPreset(preset);
            NoiseGeneratorSettings settings = vanilla.lookupOrThrow(Registries.NOISE_SETTINGS)
                    .getOrThrow(NoiseGeneratorSettings.OVERWORLD).value();
            RandomState state = (RandomState) call(null, RandomState.class, "create",
                    settings, vanilla.lookupOrThrow(Registries.NOISE), seed);
            SamplerContext context = samplerContext();
            Object climate = context == null ? null : call(state, RandomState.class, "createClimateSampler", context);
            Object result;
            try {
                result = call(source, BiomeSource.class, "createUncachedResolver", state, climate, context);
            } catch (ReflectiveOperationException e) {
                result = call(source, BiomeSource.class, "createResolver", state, climate, context);
            }
            return new BiomeSampler((BiomeResolver) result);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Kumpas.LOG.error("Biyom örnekleyici kurulamadı", e);
            return null;
        }
    }

    public String biome(int blockX, int blockY, int blockZ) {
        return resolver.getNoiseBiome(blockX >> 2, blockY >> 2, blockZ >> 2)
                .unwrapKey().map(k -> k.identifier().getPath()).orElse("unknown");
    }

    private static SamplerContext samplerContext() throws ReflectiveOperationException {
        for (Field f : SamplerContext.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && SamplerContext.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return (SamplerContext) f.get(null);
            }
        }
        for (Method m : SamplerContext.class.getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers()) && m.getParameterCount() == 0
                    && SamplerContext.class.isAssignableFrom(m.getReturnType())) {
                m.setAccessible(true);
                return (SamplerContext) m.invoke(null);
            }
        }
        return null;
    }

    /** Adı eşleşen ve tüm parametreleri verilen değerlerden doldurulabilen metodu çağırır. */
    private static Object call(Object target, Class<?> owner, String name, Object... values)
            throws ReflectiveOperationException {
        Class<?> type = target == null ? owner : target.getClass();
        search:
        for (Method m : type.getMethods()) {
            if (!m.getName().equals(name) || (target == null) != Modifier.isStatic(m.getModifiers())) continue;
            Object[] args = new Object[m.getParameterCount()];
            Class<?>[] params = m.getParameterTypes();
            for (int i = 0; i < args.length; i++) {
                for (Object v : values) {
                    if (v != null && (params[i].isInstance(v) || (params[i] == long.class && v instanceof Long))) {
                        args[i] = v;
                        break;
                    }
                }
                if (args[i] == null) continue search;
            }
            m.setAccessible(true);
            return m.invoke(target, args);
        }
        throw new NoSuchMethodException(owner.getSimpleName() + "." + name);
    }
}
