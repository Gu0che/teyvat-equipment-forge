package com.guoche.teyvat_equipment.config;

import com.electronwill.nightconfig.core.file.FileConfig;
import com.guoche.teyvat_equipment.combat.definition.WeaponDefinition;
import com.guoche.teyvat_equipment.combat.definition.WeaponDefinitions;
import com.guoche.teyvat_equipment.recycling.RecyclingValues;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.common.ForgeConfigSpec;

public final class EquipmentConfig {
    private static final String FILE_NAME = "teyvat_equipment.toml";
    private static final int MAX_COST = 1_000_000;
    private static final List<Integer> DEFAULT_LEVEL_COSTS = extendLevelCosts(
            List.of(80, 110, 150, 200, 260, 340, 430, 530, 640, 1280), requiredLevels());
    private static final List<String> DEFAULT_MATERIALS = List.of("minecraft:copper_ingot=5", "minecraft:amethyst_shard=10",
            "minecraft:iron_ingot=20", "minecraft:gold_ingot=40", "minecraft:diamond=80");

    private static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue CHARGED_ATTACK_PARTICLE_CHANCE;
    public static final ForgeConfigSpec.IntValue WEAPON_XP_PICKUP_PERCENT;
    public static final ForgeConfigSpec.ConfigValue<List<Integer>> LEVEL_COSTS;
    public static final ForgeConfigSpec.ConfigValue<List<String>> MATERIALS;
    public static final ForgeConfigSpec.ConfigValue<String> RECYCLING_OUTPUT_ITEM;
    public static final ForgeConfigSpec.ConfigValue<List<Integer>> RECYCLING_BASE_RETURNS;

    private record MaterialValues(List<String> entries, Map<ResourceLocation, Integer> experience) {}
    private static volatile MaterialValues cachedMaterials;

    static {
        var builder = new ForgeConfigSpec.Builder();
        builder.comment("元素能量 / Elemental energy").push("energy");
        CHARGED_ATTACK_PARTICLE_CHANCE = builder
                .comment("符合条件的攻击生成元素微粒的概率，0.25 表示 25%，0 关闭随机产球。",
                        "Chance to spawn a particle for an eligible attack. 0.25 is 25%; 0 disables random generation.")
                .defineInRange("chargedAttackParticleChance", 0.25, 0.0, 1.0);
        builder.pop();
        builder.comment("武器强化 / Weapon enhancement").push("growth");
        LEVEL_COSTS = builder.comment("从 +1 开始，每升一级所需的经验（非累计）。每级 1～1000000。缺少的等级沿用最后一档经验。",
                        "XP for each individual level, starting at +1. Each value is 1..1000000. Missing levels use the last cost.")
                .define("levelCosts", DEFAULT_LEVEL_COSTS, EquipmentConfig::validLevelCosts);
        MATERIALS = builder.comment("强化材料，格式为 \"模组:物品=单件经验\"。经验 0～1000000，0 禁用该材料，空列表禁用全表。",
                        "Enhancement materials as \"namespace:item=XP\". XP is 0..1000000; 0 disables an entry.")
                .define("materials", DEFAULT_MATERIALS, entries -> parseMaterials(entries) != null);
        WEAPON_XP_PICKUP_PERCENT = builder
                .comment("拾取经验球时额外获得的武器强化经验比例（0～100），0 关闭。",
                        "Bonus weapon XP as a percentage of XP picked up (0..100). 0 disables.")
                .defineInRange("weaponXpPickupPercent", 20, 0, 100);
        builder.pop();
        builder.comment("武器回收 / Weapon recycling").push("recycling");
        RECYCLING_OUTPUT_ITEM = builder.comment("返还材料 ID，必须已注册并在强化材料表中有正经验值，否则暂停回收。",
                        "Registered refund item. Recycling is disabled if its XP in the enhancement table is missing or zero.")
                .define("outputItem", RecyclingValues.DEFAULT.output().toString(),
                        value -> value instanceof String id && itemId(id) != null);
        RECYCLING_BASE_RETURNS = builder.comment("一到四星武器的基础返还数量，另按已投入经验折算。五星不回收。",
                        "Base refund for stars 1 through 4, plus the refund from invested XP. Five-star weapons are protected.")
                .define("baseReturns", RecyclingValues.DEFAULT.baseReturns(),
                        value -> validIntList(value, 4, 4, 0, 4096));
        builder.pop();
        SPEC = builder.build();
    }

    private EquipmentConfig() {}

    public static void register(ModLoadingContext context) {
        context.registerConfig(ModConfig.Type.SERVER, SPEC, FILE_NAME);
    }

    private static int requiredLevels() {
        return WeaponDefinitions.entries().stream().map(WeaponDefinitions.Entry::definition)
                .mapToInt(WeaponDefinition::maxEnhancement).max().orElse(1);
    }

    public static boolean validLevelCosts(Object value) {
        return validIntList(value, 1, WeaponDefinition.MAX_STORED_ENHANCEMENT, 1, MAX_COST);
    }

    private static List<Integer> extendLevelCosts(List<Integer> costs, int required) {
        if (costs.size() >= required) return costs;
        var extended = new ArrayList<>(costs);
        extended.addAll(Collections.nCopies(required - costs.size(), costs.get(costs.size() - 1)));
        return List.copyOf(extended);
    }

    public static void onLoading(ModConfigEvent.Loading event) {
        onConfigRead(event.getConfig());
    }

    public static void onReloading(ModConfigEvent.Reloading event) {
        onConfigRead(event.getConfig());
    }

    private static void onConfigRead(ModConfig config) {
        if (config.getSpec() != SPEC) return;
        var costs = value(LEVEL_COSTS);
        var extended = extendLevelCosts(costs, requiredLevels());
        if (extended != costs) {
            LEVEL_COSTS.set(extended);
            // FML persists local configs and dispatches Reloading. Synced copies have no output file.
            if (config.getConfigData() instanceof FileConfig) config.save();
            return;
        }

        var output = recyclingValues().output();
        if (!BuiltInRegistries.ITEM.containsKey(output)) {
            LogUtils.getLogger().warn("Weapon recycling paused: recycling.outputItem '{}' is not registered. Eligible weapons will be returned.", output);
        } else if (materialExperience(output) <= 0) {
            LogUtils.getLogger().warn("Weapon recycling paused: '{}' needs positive XP in growth.materials. Eligible weapons will be returned.", output);
        }
    }

    private static boolean validIntList(Object value, int minSize, int maxSize, int min, int max) {
        return value instanceof List<?> list && list.size() >= minSize && list.size() <= maxSize
                && list.stream().allMatch(entry -> entry instanceof Integer number && number >= min && number <= max);
    }

    private static ResourceLocation itemId(String value) {
        var id = ResourceLocation.tryParse(value);
        return value.contains(":") && id != null && !id.equals(ResourceLocation.withDefaultNamespace("air")) ? id : null;
    }

    private static Map<ResourceLocation, Integer> parseMaterials(Object value) {
        if (!(value instanceof List<?> list)) return null;
        var parsed = new LinkedHashMap<ResourceLocation, Integer>();
        for (var entry : list) {
            if (!(entry instanceof String text)) return null;
            var parts = text.split("=", -1);
            if (parts.length != 2) return null;
            var id = itemId(parts[0].trim());
            try {
                int xp = Integer.parseInt(parts[1].trim());
                if (id == null || xp < 0 || xp > MAX_COST || parsed.putIfAbsent(id, xp) != null) return null;
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return Map.copyOf(parsed);
    }

    private static <T> T value(ForgeConfigSpec.ConfigValue<T> setting) {
        return SPEC.isLoaded() ? setting.get() : setting.getDefault();
    }

    public static int weaponXpPickupPercent() {
        return value(WEAPON_XP_PICKUP_PERCENT);
    }

    public static double chargedAttackParticleChance() {
        return value(CHARGED_ATTACK_PARTICLE_CHANCE);
    }

    public static int experienceForLevel(int targetLevel) {
        var costs = value(LEVEL_COSTS);
        return costs.get(Math.min(targetLevel, costs.size()) - 1);
    }

    public static int materialExperience(ResourceLocation item) {
        var entries = value(MATERIALS);
        var current = cachedMaterials;
        if (current == null || !current.entries().equals(entries)) {
            current = new MaterialValues(List.copyOf(entries), parseMaterials(entries));
            cachedMaterials = current;
        }
        return current.experience().getOrDefault(item, 0);
    }

    public static RecyclingValues recyclingValues() {
        return new RecyclingValues(ResourceLocation.parse(value(RECYCLING_OUTPUT_ITEM)), value(RECYCLING_BASE_RETURNS));
    }
}
