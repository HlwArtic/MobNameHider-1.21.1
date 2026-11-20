package com.mobnamehider.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mobnamehider.json");
    private static Config instance = new Config();
    public boolean enabled = true;
    public List<String> hidden = new ArrayList<>();
    private Config() {}
    public static Config get() { return instance; }
    public static void load() {
        if (!Files.exists(FILE)) { save(); return; }
        try {
            Config loaded = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Config.class);
            if (loaded != null) instance = loaded;
        } catch (Exception ex) { System.err.println("[MobNameHider] Config load failed; using defaults: " + ex); }
        instance.sanitize();
    }
    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(instance), StandardCharsets.UTF_8);
        } catch (IOException ex) { System.err.println("[MobNameHider] Config save failed: " + ex); }
    }
    private void sanitize() {
        List<String> clean = new ArrayList<>();
        if (hidden != null) for (String s : hidden) if (s != null && !s.trim().isEmpty() && !hasIgnoreCase(clean, s.trim())) clean.add(s.trim());
        hidden = clean;
    }
    public boolean has(String word) { return word != null && hasIgnoreCase(hidden, word.trim()); }
    public String coveredBy(String name) {
        if (name == null) return null;
        String lower = name.toLowerCase(Locale.ROOT);
        for (String word : hidden) if (lower.contains(word.toLowerCase(Locale.ROOT)) || clean(name).contains(clean(word))) return word;
        return null;
    }
    public void add(String word) { if (word != null && !word.trim().isEmpty() && !has(word.trim())) { hidden.add(word.trim()); save(); } }
    public void remove(int index) { if (index >= 0 && index < hidden.size()) { hidden.remove(index); save(); } }
    public void setEnabled(boolean value) { enabled = value; save(); }
    private static boolean hasIgnoreCase(List<String> list, String value) { for (String s : list) if (s.equalsIgnoreCase(value)) return true; return false; }
    public static String clean(String value) { return value == null ? "" : value.replaceAll("\\s+", " ").trim().toLowerCase(Locale.ROOT); }
}
