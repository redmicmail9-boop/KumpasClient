package dev.kumpas.util;

import dev.kumpas.Kumpas;
import net.minecraft.client.OptionInstance;

import java.lang.reflect.Field;

/** OptionInstance sınır denetimini atlayarak yalnızca bellekteki değeri değiştirir. */
public final class Options {
    public static <T> void force(OptionInstance<T> option, T value) {
        try {
            Field f = OptionInstance.class.getDeclaredField("value");
            f.setAccessible(true);
            f.set(option, value);
        } catch (ReflectiveOperationException e) {
            Kumpas.LOG.error("Ayar değiştirilemedi", e);
        }
    }
}
