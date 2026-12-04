package net.ejibarra.pathtoimmortals.worldgen.dimensions;

import com.mojang.datafixers.util.Pair;
import net.ejibarra.pathtoimmortals.PathToImmortals;
import net.ejibarra.pathtoimmortals.worldgen.biome.HumanRealmBiomeBuilder;
import net.ejibarra.pathtoimmortals.worldgen.biome.ModBiome;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;

import java.util.List;
import java.util.OptionalLong;

public class ModDimensions {
    public static final ResourceKey<LevelStem> HUMAN_KEY = ResourceKey.create(Registries.LEVEL_STEM,
            new ResourceLocation(PathToImmortals.MOD_ID, "human_realm"));
    public static final ResourceKey<Level> HUMAN_LEVEL_KEY = ResourceKey.create(Registries.DIMENSION,
            new ResourceLocation(PathToImmortals.MOD_ID, "human_realm"));
    public static final ResourceKey<DimensionType> HUMAN_REALM_TYPE = ResourceKey.create(Registries.DIMENSION_TYPE,
            new ResourceLocation(PathToImmortals.MOD_ID, "human_realm_type"));


    public static void bootstrapType(BootstapContext<DimensionType> context) {
        context.register(HUMAN_REALM_TYPE, new DimensionType(
                OptionalLong.empty(),// fixedTime
                true, // hasSkylight
                false, // hasCeiling
                false, // ultraWarm
                true, // natural
                1.0, // coordinateScale
                true, // bedWorks
                true, // respawnAnchorWorks
                -64, // minY
                384, // height
                384, // logicalHeight
                BlockTags.INFINIBURN_OVERWORLD, // infiniburn
                BuiltinDimensionTypes.OVERWORLD_EFFECTS, // effectsLocation
                0.025f, // ambientLight
                new DimensionType.MonsterSettings(false, true, ConstantInt.of(7), 7)));
    }


    public static void bootstrapStem(BootstapContext<LevelStem> context) {

        HolderGetter<Biome> biomeRegistry =
                context.lookup(Registries.BIOME);

        HolderGetter<DimensionType> dimTypes =
                context.lookup(Registries.DIMENSION_TYPE);

        HolderGetter<NoiseGeneratorSettings> noiseGenSettings =
                context.lookup(Registries.NOISE_SETTINGS);

        // Generate the Human Realm biome climate entries.
        HumanRealmBiomeBuilder biomeBuilder =
                new HumanRealmBiomeBuilder();

        List<Pair<Climate.ParameterPoint, Holder<Biome>>> biomeParameters =
                biomeBuilder.build(biomeRegistry);

        // Preserve the existing Overworld terrain generator.
        NoiseBasedChunkGenerator generator =
                new NoiseBasedChunkGenerator(
                        MultiNoiseBiomeSource.createFromList(
                                new Climate.ParameterList<>(biomeParameters)
                        ),
                        noiseGenSettings.getOrThrow(
                                NoiseGeneratorSettings.OVERWORLD
                        )
                );

        LevelStem stem = new LevelStem(
                dimTypes.getOrThrow(HUMAN_REALM_TYPE),
                generator
        );

        context.register(HUMAN_KEY, stem);
    }

}
