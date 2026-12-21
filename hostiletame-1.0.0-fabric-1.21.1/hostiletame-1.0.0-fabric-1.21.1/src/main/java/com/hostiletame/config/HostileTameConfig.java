package com.hostiletame.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.hostiletame.HostileTameMod;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HostileTameConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("hostiletame.json");
    private static HostileTameConfig INSTANCE = createDefault();

    public double followStartDistance = 7.0;
    public double followStopDistance = 2.5;
    public double teleportDistance = 12.0;
    public int wanderRadius = 10;
    public boolean proactiveHostileTargeting = true;
    public boolean protectFromOwnerDamage = true;
    public boolean protectAlliesFromFriendlyFire = true;
    public boolean undeadSunlightProtection = true;
    public boolean safeCreeperExplosion = true;
    public boolean preventEndermanRandomTeleport = true;
    public boolean showActionBarFeedback = true;
    public boolean showHeartParticlesOnHeal = true;
    public boolean requireSneakToToggleMode = false;
    public Map<String, MobTameRule> mobs = new LinkedHashMap<>();

    public static HostileTameConfig get() {
        return INSTANCE;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                HostileTameConfig loaded = GSON.fromJson(reader, HostileTameConfig.class);
                if (loaded != null) {
                    if (loaded.mobs == null) {
                        loaded.mobs = new LinkedHashMap<>();
                    }
                    INSTANCE = loaded;
                    return;
                }
            } catch (IOException e) {
                HostileTameMod.LOGGER.error("Failed to read config {}, using defaults.", CONFIG_PATH, e);
            }
        }
        INSTANCE = createDefault();
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(INSTANCE, writer);
            }
        } catch (IOException e) {
            HostileTameMod.LOGGER.error("Failed to write config {}", CONFIG_PATH, e);
        }
    }

    @Nullable
    public MobTameRule getRuleFor(EntityType<?> type) {
        Identifier id = Registries.ENTITY_TYPE.getId(type);
        MobTameRule rule = mobs.get(id.toString());
        if (rule == null || !rule.enabled) {
            return null;
        }
        return rule;
    }

    private static HostileTameConfig createDefault() {
        HostileTameConfig cfg = new HostileTameConfig();
        Map<String, MobTameRule> mobs = cfg.mobs;
        mobs.put("minecraft:zombie", new MobTameRule(true, List.of("minecraft:rotten_flesh"), 0.35f, 6.0f, 30.0f));
        mobs.put("minecraft:husk", new MobTameRule(true, List.of("minecraft:rotten_flesh"), 0.35f, 6.0f, 32.0f));
        mobs.put("minecraft:drowned", new MobTameRule(true, List.of("minecraft:rotten_flesh", "minecraft:copper_ingot"), 0.30f, 6.0f, 30.0f));
        mobs.put("minecraft:skeleton", new MobTameRule(true, List.of("minecraft:bone"), 0.33f, 6.0f, 28.0f));
        mobs.put("minecraft:stray", new MobTameRule(true, List.of("minecraft:bone"), 0.30f, 6.0f, 28.0f));
        mobs.put("minecraft:bogged", new MobTameRule(true, List.of("minecraft:bone", "minecraft:brown_mushroom"), 0.30f, 6.0f, 24.0f));
        mobs.put("minecraft:wither_skeleton", new MobTameRule(true, List.of("minecraft:coal", "minecraft:bone"), 0.22f, 8.0f, 40.0f));
        mobs.put("minecraft:creeper", new MobTameRule(true, List.of("minecraft:gunpowder"), 0.25f, 6.0f, 26.0f));
        mobs.put("minecraft:spider", new MobTameRule(true, List.of("minecraft:string", "minecraft:spider_eye"), 0.38f, 5.0f, 26.0f));
        mobs.put("minecraft:cave_spider", new MobTameRule(true, List.of("minecraft:spider_eye", "minecraft:string"), 0.32f, 5.0f, 22.0f));
        mobs.put("minecraft:enderman", new MobTameRule(true, List.of("minecraft:ender_pearl"), 0.20f, 10.0f, 50.0f));
        mobs.put("minecraft:blaze", new MobTameRule(true, List.of("minecraft:blaze_rod", "minecraft:blaze_powder"), 0.22f, 8.0f, 32.0f));
        mobs.put("minecraft:breeze", new MobTameRule(true, List.of("minecraft:breeze_rod"), 0.25f, 8.0f, 36.0f));
        mobs.put("minecraft:witch", new MobTameRule(true, List.of("minecraft:glowstone_dust", "minecraft:redstone", "minecraft:glass_bottle"), 0.25f, 6.0f, 32.0f));
        mobs.put("minecraft:slime", new MobTameRule(true, List.of("minecraft:slime_ball"), 0.45f, 5.0f, 24.0f));
        mobs.put("minecraft:magma_cube", new MobTameRule(true, List.of("minecraft:magma_cream"), 0.35f, 6.0f, 28.0f));
        mobs.put("minecraft:phantom", new MobTameRule(true, List.of("minecraft:phantom_membrane"), 0.28f, 6.0f, 26.0f));
        mobs.put("minecraft:pillager", new MobTameRule(true, List.of("minecraft:emerald"), 0.30f, 6.0f, 32.0f));
        mobs.put("minecraft:vindicator", new MobTameRule(true, List.of("minecraft:emerald"), 0.25f, 8.0f, 36.0f));
        mobs.put("minecraft:evoker", new MobTameRule(true, List.of("minecraft:emerald", "minecraft:totem_of_undying"), 0.15f, 10.0f, 40.0f));
        mobs.put("minecraft:piglin", new MobTameRule(true, List.of("minecraft:gold_ingot", "minecraft:porkchop"), 0.35f, 6.0f, 28.0f));
        mobs.put("minecraft:zombified_piglin", new MobTameRule(true, List.of("minecraft:gold_nugget", "minecraft:rotten_flesh"), 0.40f, 6.0f, 32.0f));
        mobs.put("minecraft:guardian", new MobTameRule(true, List.of("minecraft:prismarine_shard", "minecraft:cod"), 0.25f, 6.0f, 36.0f));
        mobs.put("minecraft:hoglin", new MobTameRule(true, List.of("minecraft:crimson_fungus"), 0.25f, 8.0f, 45.0f));
        mobs.put("minecraft:ghast", new MobTameRule(true, List.of("minecraft:ghast_tear"), 0.20f, 8.0f, 28.0f));
        mobs.put("minecraft:shulker", new MobTameRule(true, List.of("minecraft:shulker_shell"), 0.22f, 8.0f, 40.0f));
        return cfg;
    }
}
