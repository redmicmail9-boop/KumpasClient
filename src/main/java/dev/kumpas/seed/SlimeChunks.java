package dev.kumpas.seed;

import java.util.Random;

public final class SlimeChunks {
    public static boolean isSlime(long seed, int x, int z) {
        long mixed = seed
                + (long) (x * x * 0x4c1906)
                + (long) (x * 0x5ac0db)
                + (long) (z * z) * 0x4307a7L
                + (long) (z * 0x5f24f) ^ 0x3ad8025fL;
        return new Random(mixed).nextInt(10) == 0;
    }
}
