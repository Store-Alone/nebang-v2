package com.example.autochop;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Semua pengaturan. Yang ada di UI disimpan ke config/autochop.json. */
public final class AutoChopConfig {
    private AutoChopConfig() {}

    // ---- Diatur lewat UI ----
    /** Radius area (blok), dihitung dari posisi & arah hadap pemain saat START. */
    public static int radiusFront = 25;
    public static int radiusBack = 10;
    public static int radiusLeft = 20;
    public static int radiusRight = 20;

    public static boolean autoEat = true;
    public static boolean autoPlant = true;
    /** Tanpa jeda: tebang -> langsung pohon berikutnya, daun penghalang dihancurkan, lari saat jalan. */
    public static boolean productive = true;
    public static boolean breakLeaves = true;
    /** Berhenti kalau ada mob hostile dekat / kena damage. */
    public static boolean safetyStop = true;

    public static int eatBelowFood = 14;
    /** 1..10, makin besar makin halus (dan makin lambat) kameranya. */
    public static int cameraSmooth = 5;

    // ---- Safety ----
    public static float minHealth = 8.0f;
    public static double hostileRadius = 12.0;
    public static int minAxeDurability = 10;

    // ---- Pathfinding ----
    public static double searchBudgetMs = 2.0;
    public static int maxSearchNodes = 8000;
    public static int replanIntervalTicks = 30;
    public static int stuckTicks = 60;
    public static double stuckMinMove = 0.5;
    public static int maxStuckFails = 3;

    // ---- Pohon ----
    public static int maxTreeLogs = 200;
    public static int minLeaves = 3;
    public static int blacklistTicks = 6000;

    // ---- Timeout ----
    public static int walkTimeoutTicks = 900;
    public static int breakTimeoutTicks = 200;

    public static float cameraSmoothSeconds() {
        return 0.04f + (cameraSmooth - 1) * 0.04f;
    }

    // ---------------------------------------------------------------- simpan / muat

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("autochop.json");
    }

    public static void load() {
        try {
            Path f = file();
            if (!Files.exists(f)) return;
            JsonObject o = JsonParser.parseString(Files.readString(f)).getAsJsonObject();
            radiusFront = clamp(getInt(o, "radiusFront", radiusFront), 0, 64);
            radiusBack = clamp(getInt(o, "radiusBack", radiusBack), 0, 64);
            radiusLeft = clamp(getInt(o, "radiusLeft", radiusLeft), 0, 64);
            radiusRight = clamp(getInt(o, "radiusRight", radiusRight), 0, 64);
            autoEat = getBool(o, "autoEat", autoEat);
            autoPlant = getBool(o, "autoPlant", autoPlant);
            productive = getBool(o, "productive", productive);
            breakLeaves = getBool(o, "breakLeaves", breakLeaves);
            safetyStop = getBool(o, "safetyStop", safetyStop);
            eatBelowFood = clamp(getInt(o, "eatBelowFood", eatBelowFood), 1, 19);
            cameraSmooth = clamp(getInt(o, "cameraSmooth", cameraSmooth), 1, 10);
        } catch (Exception ignored) {
            // file rusak: pakai default
        }
    }

    public static void save() {
        try {
            JsonObject o = new JsonObject();
            o.addProperty("radiusFront", radiusFront);
            o.addProperty("radiusBack", radiusBack);
            o.addProperty("radiusLeft", radiusLeft);
            o.addProperty("radiusRight", radiusRight);
            o.addProperty("autoEat", autoEat);
            o.addProperty("autoPlant", autoPlant);
            o.addProperty("productive", productive);
            o.addProperty("breakLeaves", breakLeaves);
            o.addProperty("safetyStop", safetyStop);
            o.addProperty("eatBelowFood", eatBelowFood);
            o.addProperty("cameraSmooth", cameraSmooth);
            Path f = file();
            Files.createDirectories(f.getParent());
            Files.writeString(f, new GsonBuilder().setPrettyPrinting().create().toJson(o));
        } catch (Exception ignored) {
            // gagal simpan tidak boleh bikin crash
        }
    }

    private static int getInt(JsonObject o, String key, int def) {
        return o.has(key) ? o.get(key).getAsInt() : def;
    }

    private static boolean getBool(JsonObject o, String key, boolean def) {
        return o.has(key) ? o.get(key).getAsBoolean() : def;
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
