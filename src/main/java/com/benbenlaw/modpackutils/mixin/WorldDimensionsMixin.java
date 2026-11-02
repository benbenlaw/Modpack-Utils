package com.benbenlaw.modpackutils.mixin;

import com.benbenlaw.modpackutils.ModpackUtils;
import com.benbenlaw.modpackutils.config.MUConfig;
import com.mojang.serialization.Lifecycle;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Mixin(WorldDimensions.class)
public class WorldDimensionsMixin {

    // Hooked on bake so datapack defined dimensions (which take priority over the preset ones) are flattened too
    @Inject(method = "bake", at = @At("RETURN"), cancellable = true)
    private void benbenlaw$flatDimensions(Registry<LevelStem> baseDimensions, CallbackInfoReturnable<WorldDimensions.Complete> cir) {
        if (!MUConfig.flatDimensions.get()) return;

        WorldDimensions.Complete complete = cir.getReturnValue();
        Registry<LevelStem> dimensions = complete.dimensions();

        LevelStem overworld = dimensions.getValue(LevelStem.OVERWORLD);
        if (overworld == null || !(overworld.generator() instanceof FlatLevelSource flatOverworld)) return;

        FlatLevelGeneratorSettings overworldSettings = flatOverworld.settings();
        Map<Identifier, Identifier> configuredBiomes = new HashMap<>();
        for (String entry : MUConfig.flatDimensionBiomes.get()) {
            String[] parts = entry.split("=", 2);
            Identifier dim = parts.length == 2 ? Identifier.tryParse(parts[0].trim()) : null;
            Identifier biomeId = parts.length == 2 ? Identifier.tryParse(parts[1].trim()) : null;
            if (dim == null || biomeId == null) {
                ModpackUtils.LOGGER.warn("Invalid Flat Dimension Biomes entry: {}", entry);
                continue;
            }
            configuredBiomes.put(dim, biomeId);
        }
        Map<Identifier, List<FlatLayerInfo>> configuredLayers = parseLayers();
        WritableRegistry<LevelStem> flattened = new MappedRegistry<>(Registries.LEVEL_STEM, dimensions.registryLifecycle());

        dimensions.registryKeySet().forEach(key -> {
            LevelStem stem = dimensions.getValue(key);
            if (stem == null) return;

            if (key != LevelStem.OVERWORLD && !(stem.generator() instanceof FlatLevelSource)) {
                Holder<Biome> biome = overworldSettings.getBiome();
                try {
                    Set<Holder<Biome>> original = stem.generator().getBiomeSource().possibleBiomes();
                    Identifier configured = configuredBiomes.get(key.identifier());
                    if (configured != null) {
                        Set<Holder<Biome>> all = new HashSet<>(original);
                        dimensions.registryKeySet().forEach(other -> {
                            LevelStem otherStem = dimensions.getValue(other);
                            if (otherStem != null) all.addAll(otherStem.generator().getBiomeSource().possibleBiomes());
                        });
                        Holder<Biome> found = all.stream().filter(h -> h.unwrapKey().map(k -> k.identifier().equals(configured)).orElse(false)).findFirst().orElse(null);
                        if (found != null) biome = found;
                        else ModpackUtils.LOGGER.warn("Flat Dimension Biomes: biome {} was not found in any dimension for {}", configured, key.identifier());
                    }
                    else if (original.size() == 1) biome = original.iterator().next();
                    else if (key == LevelStem.NETHER) biome = findBiome(original, Biomes.NETHER_WASTES, biome);
                    else if (key == LevelStem.END) biome = findBiome(original, Biomes.THE_END, biome);
                } catch (Exception e) {
                    ModpackUtils.LOGGER.warn("Could not find a biome for {}, using the overworld flat biome", key.identifier());
                }

                List<FlatLayerInfo> layers = configuredLayers.getOrDefault(key.identifier(), overworldSettings.getLayersInfo());
                FlatLevelGeneratorSettings settings = overworldSettings.withBiomeAndLayers(
                        layers, overworldSettings.structureOverrides(), biome);
                if (MUConfig.flatDimensionFeatures.get()) settings.setDecoration();
                stem = new LevelStem(stem.type(), new FlatLevelSource(settings));
            }

            flattened.register(key, stem, new RegistrationInfo(java.util.Optional.empty(), Lifecycle.stable()));
        });

        cir.setReturnValue(new WorldDimensions.Complete(flattened.freeze(), complete.specialWorldProperty()));
    }

    private static Map<Identifier, List<FlatLayerInfo>> parseLayers() {
        Map<Identifier, List<FlatLayerInfo>> result = new HashMap<>();
        for (String entry : MUConfig.flatDimensionLayers.get()) {
            String[] parts = entry.split("=", 2);
            Identifier dim = parts.length == 2 ? Identifier.tryParse(parts[0].trim()) : null;
            List<FlatLayerInfo> layers = new ArrayList<>();
            try {
                if (dim != null) {
                    for (String layer : parts[1].split(",")) {
                        String[] blockAndHeight = layer.trim().split("[*]");
                        Identifier blockId = Identifier.tryParse(blockAndHeight[0].trim());
                        int height = blockAndHeight.length > 1 ? Integer.parseInt(blockAndHeight[1].trim()) : 1;
                        Block block = BuiltInRegistries.BLOCK.getOptional(blockId).orElseThrow();
                        layers.add(new FlatLayerInfo(height, block));
                    }
                }
            } catch (Exception e) {
                dim = null;
            }
            if (dim == null || layers.isEmpty()) {
                ModpackUtils.LOGGER.warn("Invalid Flat Dimension Layers entry: {}", entry);
                continue;
            }
            result.put(dim, layers);
        }
        return result;
    }

    private static Holder<Biome> findBiome(Set<Holder<Biome>> biomes, ResourceKey<Biome> wanted, Holder<Biome> fallback) {
        return biomes.stream()
                .filter(holder -> holder.is(wanted))
                .findFirst()
                .orElse(fallback);
    }
}
