package com.github.hahahha.afk_guard;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

public class AfkGuardConfig {
    private static final String CONFIG_PATH = "config/afk_guard.json";
    private static final String KEY_PROTECTION_DELAY_SECONDS = "protection_delay_seconds";
    private static final String KEY_MINIMUM_STARVATION_HEALTH = "minimum_starvation_health";
    private static final int DEFAULT_PROTECTION_DELAY_SECONDS = 5 * 60;
    private static final float DEFAULT_MINIMUM_STARVATION_HEALTH = 3.0F;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static int protectionDelaySeconds = DEFAULT_PROTECTION_DELAY_SECONDS;
    private static float minimumStarvationHealth = DEFAULT_MINIMUM_STARVATION_HEALTH;
    private static boolean loaded;
    private static long lastLoadedModified;
    private static long nextFileCheckMillis;

    private AfkGuardConfig() {
    }

    public static synchronized void load() {
        if (loaded) {
            return;
        }

        readFromFile();
        loaded = true;
    }

    public static synchronized void reloadFromFile() {
        readFromFile();
        loaded = true;
    }

    public static synchronized int getProtectionDelaySeconds() {
        reloadIfChanged();
        return protectionDelaySeconds;
    }

    public static synchronized void setProtectionDelaySeconds(int seconds) {
        load();
        protectionDelaySeconds = Math.max(seconds, 0);
        save();
    }

    public static synchronized float getMinimumStarvationHealth() {
        reloadIfChanged();
        return minimumStarvationHealth;
    }

    public static synchronized void setMinimumStarvationHealth(float health) {
        load();
        minimumStarvationHealth = Math.max(health, 0.0F);
        save();
    }

    public static int getProtectionDelayTicks() {
        return getProtectionDelaySeconds() * 20;
    }

    private static void reloadIfChanged() {
        if (!loaded) {
            load();
            return;
        }

        long now = System.currentTimeMillis();
        if (now < nextFileCheckMillis) {
            return;
        }
        nextFileCheckMillis = now + 1000L;

        File file = new File(CONFIG_PATH);
        long lastModified = file.exists() ? file.lastModified() : -1L;
        if (lastModified != lastLoadedModified) {
            readFromFile();
        }
    }

    private static void readFromFile() {
        JsonObject root = null;
        File file = new File(CONFIG_PATH);
        if (file.exists()) {
            try (InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                JsonElement element = new JsonParser().parse(reader);
                if (element != null && element.isJsonObject()) {
                    root = element.getAsJsonObject();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (root != null) {
            protectionDelaySeconds = readInt(root, KEY_PROTECTION_DELAY_SECONDS, DEFAULT_PROTECTION_DELAY_SECONDS, 0);
            minimumStarvationHealth = readFloat(root, KEY_MINIMUM_STARVATION_HEALTH, DEFAULT_MINIMUM_STARVATION_HEALTH, 0.0F);
        }

        save();
    }

    private static int readInt(JsonObject root, String key, int fallback, int min) {
        JsonElement element = root.get(key);
        if (element == null) {
            return fallback;
        }
        try {
            if (element.isJsonObject()) {
                element = element.getAsJsonObject().get("value");
            }
            if (element != null && element.isJsonPrimitive()) {
                return Math.max(element.getAsInt(), min);
            }
        } catch (RuntimeException ignored) {
        }
        return fallback;
    }

    private static float readFloat(JsonObject root, String key, float fallback, float min) {
        JsonElement element = root.get(key);
        if (element == null) {
            return fallback;
        }
        try {
            if (element.isJsonObject()) {
                element = element.getAsJsonObject().get("value");
            }
            if (element != null && element.isJsonPrimitive()) {
                return Math.max(element.getAsFloat(), min);
            }
        } catch (RuntimeException ignored) {
        }
        return fallback;
    }

    private static void save() {
        File file = new File(CONFIG_PATH);
        File parent = file.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }

        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            GSON.toJson(createJson(), writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
        lastLoadedModified = file.exists() ? file.lastModified() : -1L;
    }

    private static JsonObject createJson() {
        JsonObject root = new JsonObject();
        root.addProperty("_comment_zh", "AFK Guard 配置。运行中修改本文件会自动热加载，最多约 1 秒延迟。");
        root.addProperty("_comment_en", "AFK Guard config. Changes to this file are hot-loaded in game, usually within about 1 second.");
        root.add(KEY_PROTECTION_DELAY_SECONDS, configEntry(
                protectionDelaySeconds,
                "玩家无操作多少秒后启用饥饿保护。设为 0 表示立即允许保护。",
                "Seconds of no player activity before starvation protection starts. Set to 0 to allow protection immediately."
        ));
        root.add(KEY_MINIMUM_STARVATION_HEALTH, configEntry(
                minimumStarvationHealth,
                "饥饿伤害不会让挂机玩家低于这个生命值。3.0 等于 1.5 颗心。",
                "Starvation damage will not reduce an AFK player below this health value. 3.0 equals 1.5 hearts."
        ));
        return root;
    }

    private static JsonObject configEntry(Number value, String commentZh, String commentEn) {
        JsonObject entry = new JsonObject();
        entry.addProperty("comment_zh", commentZh);
        entry.addProperty("comment_en", commentEn);
        entry.addProperty("value", value);
        return entry;
    }
}
