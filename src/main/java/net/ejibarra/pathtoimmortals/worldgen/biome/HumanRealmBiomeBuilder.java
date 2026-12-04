
package net.ejibarra.pathtoimmortals.worldgen.biome;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

import java.util.ArrayList;
import java.util.List;

public class HumanRealmBiomeBuilder {

    private static final Climate.Parameter FULL =
            Climate.Parameter.span(-1.0F, 1.0F);

    // ============================================================
    // VANILLA TEMPERATURE BANDS
    // ============================================================

    private static final Climate.Parameter[] TEMPERATURE = {
            span(-1.00F, -0.45F), // T0: Frozen
            span(-0.45F, -0.15F), // T1: Cold
            span(-0.15F,  0.20F), // T2: Temperate
            span( 0.20F,  0.55F), // T3: Warm
            span( 0.55F,  1.00F)  // T4: Hot
    };

    // ============================================================
    // VANILLA HUMIDITY BANDS
    // ============================================================

    private static final Climate.Parameter[] HUMIDITY = {
            span(-1.00F, -0.35F), // H0: Very dry
            span(-0.35F, -0.10F), // H1: Dry
            span(-0.10F,  0.10F), // H2: Moderate
            span( 0.10F,  0.30F), // H3: Humid
            span( 0.30F,  1.00F)  // H4: Very humid
    };

    // ============================================================
    // VANILLA EROSION BANDS
    // ============================================================

    private static final Climate.Parameter[] EROSION = {
            span(-1.0000F, -0.7800F), // E0
            span(-0.7800F, -0.3750F), // E1
            span(-0.3750F, -0.2225F), // E2
            span(-0.2225F,  0.0500F), // E3
            span( 0.0500F,  0.4500F), // E4
            span( 0.4500F,  0.5500F), // E5
            span( 0.5500F,  1.0000F)  // E6
    };

    // ============================================================
    // VANILLA CONTINENTALNESS BANDS
    // ============================================================

    private static final Climate.Parameter MUSHROOM =
            span(-1.20F, -1.05F);

    private static final Climate.Parameter DEEP_OCEAN =
            span(-1.05F, -0.455F);

    private static final Climate.Parameter OCEAN =
            span(-0.455F, -0.19F);

    private static final Climate.Parameter COAST =
            span(-0.19F, -0.11F);

    private static final Climate.Parameter NEAR_INLAND =
            span(-0.11F, 0.03F);

    private static final Climate.Parameter MID_INLAND =
            span(0.03F, 0.30F);

    private static final Climate.Parameter FAR_INLAND =
            span(0.30F, 1.00F);

    private static final Climate.Parameter[] INLAND = {
            NEAR_INLAND, MID_INLAND, FAR_INLAND
    };

    // ============================================================
    // VANILLA WEIRDNESS SLICES
    // ============================================================

    private enum Terrain {
        VALLEY, LOW, MID, HIGH, PEAK
    }

    private static final Climate.Parameter[] WEIRDNESS = {
            span(-1.0000000F, -0.93333334F),
            span(-0.93333334F, -0.76666670F),
            span(-0.76666670F, -0.56666666F),
            span(-0.56666666F, -0.40000000F),
            span(-0.40000000F, -0.26666668F),
            span(-0.26666668F, -0.05000000F),
            span(-0.05000000F,  0.05000000F),
            span( 0.05000000F,  0.26666668F),
            span( 0.26666668F,  0.40000000F),
            span( 0.40000000F,  0.56666666F),
            span( 0.56666666F,  0.76666670F),
            span( 0.76666670F,  0.93333334F),
            span( 0.93333334F,  1.00000000F)
    };

    private static final Terrain[] TERRAIN = {
            Terrain.MID,
            Terrain.HIGH,
            Terrain.PEAK,
            Terrain.HIGH,
            Terrain.MID,
            Terrain.LOW,
            Terrain.VALLEY,
            Terrain.LOW,
            Terrain.MID,
            Terrain.HIGH,
            Terrain.PEAK,
            Terrain.HIGH,
            Terrain.MID
    };

    // ============================================================
    // BUILD ALL BIOME PARAMETER ENTRIES
    // ============================================================

    public List<Pair<Climate.ParameterPoint, Holder<Biome>>> build(
            HolderGetter<Biome> biomeRegistry) {

        List<Pair<Climate.ParameterPoint, Holder<Biome>>> entries =
                new ArrayList<>();

        addOceans(entries, biomeRegistry);
        addCoasts(entries, biomeRegistry);
        addInlandBiomes(entries, biomeRegistry);
        addUndergroundBiomes(entries, biomeRegistry);

        return entries;
    }

    // ============================================================
    // OCEANS
    // ============================================================

    private void addOceans(
            List<Pair<Climate.ParameterPoint, Holder<Biome>>> entries,
            HolderGetter<Biome> registry) {

        addSurface(entries, registry, FULL, FULL, MUSHROOM,
                FULL, FULL, Biomes.MUSHROOM_FIELDS);

        ResourceKey<Biome>[] deepOceans = new ResourceKey[]{
                Biomes.DEEP_FROZEN_OCEAN,
                Biomes.DEEP_COLD_OCEAN,
                Biomes.DEEP_OCEAN,
                Biomes.DEEP_LUKEWARM_OCEAN,
                Biomes.WARM_OCEAN
        };

        ResourceKey<Biome>[] oceans = new ResourceKey[]{
                Biomes.FROZEN_OCEAN,
                Biomes.COLD_OCEAN,
                Biomes.OCEAN,
                Biomes.LUKEWARM_OCEAN,
                Biomes.WARM_OCEAN
        };

        for (int t = 0; t < TEMPERATURE.length; t++) {

            addSurface(entries, registry,
                    TEMPERATURE[t], FULL, DEEP_OCEAN,
                    FULL, FULL, deepOceans[t]);

            addSurface(entries, registry,
                    TEMPERATURE[t], FULL, OCEAN,
                    FULL, FULL, oceans[t]);
        }
    }

    // ============================================================
    // COASTS
    // ============================================================

    private void addCoasts(
            List<Pair<Climate.ParameterPoint, Holder<Biome>>> entries,
            HolderGetter<Biome> registry) {

        for (int t = 0; t < TEMPERATURE.length; t++) {

            ResourceKey<Biome> beach;

            if (t == 0) {
                beach = Biomes.SNOWY_BEACH;
            } else if (t == 4) {
                beach = Biomes.DESERT;
            } else {
                beach = Biomes.BEACH;
            }

            for (int e = 0; e < EROSION.length; e++) {

                ResourceKey<Biome> selected = beach;

                // Rugged coasts can produce stone shorelines.
                if (e <= 1 && t > 0 && t < 4) {
                    selected = Biomes.STONY_SHORE;
                }

                addSurface(entries, registry,
                        TEMPERATURE[t], FULL, COAST,
                        EROSION[e], FULL, selected);
            }
        }
    }

    // ============================================================
    // INLAND BIOMES
    // ============================================================

    private void addInlandBiomes(
            List<Pair<Climate.ParameterPoint, Holder<Biome>>> entries,
            HolderGetter<Biome> registry) {

        for (int w = 0; w < WEIRDNESS.length; w++) {

            Terrain terrain = TERRAIN[w];
            Climate.Parameter weirdness = WEIRDNESS[w];

            // Negative and positive weirdness can select variants.
            boolean positiveWeirdness = w >= 7;

            for (int t = 0; t < TEMPERATURE.length; t++) {
                for (int h = 0; h < HUMIDITY.length; h++) {
                    for (int e = 0; e < EROSION.length; e++) {
                        for (int c = 0; c < INLAND.length; c++) {

                            ResourceKey<Biome> biome = selectBiome(
                                    t, h, e, c,
                                    terrain, positiveWeirdness
                            );

                            addSurface(entries, registry,
                                    TEMPERATURE[t],
                                    HUMIDITY[h],
                                    INLAND[c],
                                    EROSION[e],
                                    weirdness,
                                    biome);
                        }
                    }
                }
            }
        }
    }

    // ============================================================
    // BIOME SELECTION
    // ============================================================

    private ResourceKey<Biome> selectBiome(
            int temperature,
            int humidity,
            int erosion,
            int inland,
            Terrain terrain,
            boolean positiveWeirdness) {

        // --------------------------------------------------------
        // PEAKS AND MOUNTAINS
        // --------------------------------------------------------

        if (terrain == Terrain.PEAK && erosion <= 2) {

            if (temperature <= 1) {
                return positiveWeirdness
                        ? Biomes.FROZEN_PEAKS
                        : Biomes.JAGGED_PEAKS;
            }

            if (temperature <= 3) {
                return Biomes.STONY_PEAKS;
            }

            return ModBiome.DESOLATE_DESERT;
        }

        if (terrain == Terrain.HIGH && erosion <= 1) {

            if (temperature <= 1) {
                return humidity <= 1
                        ? Biomes.SNOWY_SLOPES
                        : Biomes.GROVE;
            }

            if (temperature == 4) {
                return ModBiome.DESOLATE_DESERT;
            }
        }

        // --------------------------------------------------------
        // RIVERS AND VALLEYS
        // --------------------------------------------------------

        if (terrain == Terrain.VALLEY && erosion <= 5) {

            return temperature == 0
                    ? Biomes.FROZEN_RIVER
                    : Biomes.RIVER;
        }

        // --------------------------------------------------------
        // SWAMPS AND WETLANDS
        // --------------------------------------------------------

        if (erosion == 6 && humidity >= 3
                && terrain != Terrain.PEAK) {

            if (temperature == 2 || temperature == 3) {
                return Biomes.SWAMP;
            }
        }

        // --------------------------------------------------------
        // SNOWY REGIONS
        // --------------------------------------------------------

        if (temperature == 0) {
            return Biomes.SNOWY_PLAINS;
        }

        // --------------------------------------------------------
        // DESERT AND DESOLATE DESERT
        // --------------------------------------------------------

        if (temperature == 4) {

            if (humidity <= 1 &&
                    (terrain == Terrain.HIGH ||
                            terrain == Terrain.PEAK ||
                            (positiveWeirdness && erosion <= 3))) {

                return ModBiome.DESOLATE_DESERT;
            }

            return Biomes.DESERT;
        }

        // --------------------------------------------------------
        // ANCIENT GARDEN
        // --------------------------------------------------------

        // Rare: humid, smoother, interior land.
        if (temperature >= 2 &&
                humidity == 4 &&
                erosion >= 4 &&
                inland >= 1 &&
                positiveWeirdness &&
                (terrain == Terrain.MID ||
                        terrain == Terrain.LOW)) {

            return ModBiome.ANCIENT_GARDEN;
        }

        // --------------------------------------------------------
        // SPORELANDS
        // --------------------------------------------------------

        // Humid environments, especially negative weirdness.
        if (temperature >= 1 &&
                humidity >= 3 &&
                !positiveWeirdness &&
                erosion >= 3 &&
                terrain != Terrain.PEAK) {

            return ModBiome.SPORELAND;
        }

        // --------------------------------------------------------
        // THE HALLOWED
        // --------------------------------------------------------

        if (humidity >= 2 && temperature <= 3) {
            return ModBiome.THE_HALLOWED;
        }

        // --------------------------------------------------------
        // PLAINS
        // --------------------------------------------------------

        return Biomes.PLAINS;
    }

    // ============================================================
    // UNDERGROUND BIOMES
    // ============================================================

    private void addUndergroundBiomes(
            List<Pair<Climate.ParameterPoint, Holder<Biome>>> entries,
            HolderGetter<Biome> registry) {

        addEntry(entries, registry,
                FULL, FULL,
                span(0.80F, 1.00F),
                FULL,
                span(0.20F, 0.90F),
                FULL,
                0.0F,
                Biomes.DRIPSTONE_CAVES);

        addEntry(entries, registry,
                FULL,
                span(0.70F, 1.00F),
                FULL, FULL,
                span(0.20F, 0.90F),
                FULL,
                0.0F,
                Biomes.LUSH_CAVES);

        addEntry(entries, registry,
                FULL, FULL, FULL,
                span(-1.00F, -0.375F),
                Climate.Parameter.point(1.10F),
                FULL,
                0.0F,
                Biomes.DEEP_DARK);
    }

    // ============================================================
    // HELPER METHODS
    // ============================================================

    private static Climate.Parameter span(float min, float max) {
        return Climate.Parameter.span(min, max);
    }

    private void addSurface(
            List<Pair<Climate.ParameterPoint, Holder<Biome>>> entries,
            HolderGetter<Biome> registry,
            Climate.Parameter temperature,
            Climate.Parameter humidity,
            Climate.Parameter continentalness,
            Climate.Parameter erosion,
            Climate.Parameter weirdness,
            ResourceKey<Biome> biome) {

        // Vanilla uses two surface depth targets.
        addEntry(entries, registry,
                temperature, humidity, continentalness,
                erosion, Climate.Parameter.point(0.0F),
                weirdness, 0.0F, biome);

        addEntry(entries, registry,
                temperature, humidity, continentalness,
                erosion, Climate.Parameter.point(1.0F),
                weirdness, 0.0F, biome);
    }

    private void addEntry(
            List<Pair<Climate.ParameterPoint, Holder<Biome>>> entries,
            HolderGetter<Biome> registry,
            Climate.Parameter temperature,
            Climate.Parameter humidity,
            Climate.Parameter continentalness,
            Climate.Parameter erosion,
            Climate.Parameter depth,
            Climate.Parameter weirdness,
            float offset,
            ResourceKey<Biome> biome) {

        entries.add(Pair.of(
                Climate.parameters(
                        temperature,
                        humidity,
                        continentalness,
                        erosion,
                        depth,
                        weirdness,
                        offset
                ),
                registry.getOrThrow(biome)
        ));
    }
}
