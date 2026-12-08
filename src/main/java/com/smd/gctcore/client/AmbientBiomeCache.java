package com.smd.gctcore.client;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public final class AmbientBiomeCache {

    private static final Map<String, Pattern> PATTERNS = new HashMap<>();
    private static final Map<String, BiomeMatches> BIOMES = new HashMap<>();

    private AmbientBiomeCache() {
    }

    public static boolean matches(String biomeName, String[] names) {
        BiomeMatches biome = BIOMES.computeIfAbsent(biomeName, BiomeMatches::new);
        for (String name : names) {
            Boolean result = biome.results.get(name);
            if (result == null) {
                // 保留原来的正则语义与短路顺序；每条规则首次使用时才编译。
                Pattern pattern = PATTERNS.computeIfAbsent(name,
                        rule -> Pattern.compile(".*" + rule.replace("*", ".*") + ".*"));
                result = pattern.matcher(biome.normalizedName).matches();
                biome.results.put(name, result);
            }
            if (result) {
                return true;
            }
        }
        return false;
    }

    public static void clear() {
        PATTERNS.clear();
        BIOMES.clear();
    }

    private static final class BiomeMatches {

        private final String normalizedName;
        private final Map<String, Boolean> results = new HashMap<>();

        private BiomeMatches(String name) {
            // 与 AmbientSounds 一致：仅群系名称转小写，并将下划线替换为空格。
            normalizedName = name.toLowerCase().replace("_", " ");
        }
    }
}
