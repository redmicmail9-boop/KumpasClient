package dev.kumpas.seed;

import java.util.Random;
import java.util.Set;

/** Vanilla "random spread" yerleşimine göre aday chunk'lar. Arazi denetimi yapılmaz: tahmindir. */
public final class Structures {
    public enum Type {
        VILLAGE("structure.kumpas-client.village", 0xFFFFD54F, 34, 8, 10387312, false,
                Set.of("plains", "desert", "savanna", "snowy_plains", "taiga", "meadow")),
        DESERT_TEMPLE("structure.kumpas-client.desert_temple", 0xFFFF8A65, 32, 8, 14357617, false, Set.of("desert")),
        JUNGLE_TEMPLE("structure.kumpas-client.jungle_temple", 0xFFAED581, 32, 8, 14357619, false, Set.of("jungle", "bamboo_jungle")),
        ANCIENT_CITY("structure.kumpas-client.ancient_city", 0xFF4DD0E1, 24, 8, 20083232, false, Set.of("deep_dark")),
        MONUMENT("structure.kumpas-client.monument", 0xFFBA68C8, 32, 5, 10387313, true,
                Set.of("deep_ocean", "deep_cold_ocean", "deep_frozen_ocean", "deep_lukewarm_ocean"));

        private final String labelKey;

        public String label() {
            return dev.kumpas.util.Lang.get(labelKey);
        }

        public final int color, spacing, separation, salt;
        public final boolean triangular;
        public final Set<String> biomes;

        Type(String label, int color, int spacing, int separation, int salt, boolean triangular, Set<String> biomes) {
            this.labelKey = label;
            this.color = color;
            this.spacing = spacing;
            this.separation = separation;
            this.salt = salt;
            this.triangular = triangular;
            this.biomes = biomes;
        }

        /** Antik kent derinde, diğerleri yüzeyde aranır. */
        public int sampleY() {
            return this == ANCIENT_CITY ? -51 : 64;
        }
    }

    /** Bölge (rx, rz) içindeki aday chunk: {chunkX, chunkZ}. */
    public static int[] candidate(Type t, long seed, int rx, int rz) {
        Random r = new Random(rx * 341873128712L + rz * 132897987541L + seed + t.salt);
        int range = t.spacing - t.separation;
        int ox = offset(r, range, t.triangular);
        int oz = offset(r, range, t.triangular);
        return new int[] {rx * t.spacing + ox, rz * t.spacing + oz};
    }

    private static int offset(Random r, int range, boolean triangular) {
        return triangular ? (r.nextInt(range) + r.nextInt(range)) / 2 : r.nextInt(range);
    }
}
