package com.militarycompass.config;

import net.fabricmc.loader.api.FabricLoader;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class CompassConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "militarycompass.json");
    
    private static CompassConfig INSTANCE;
    
    public boolean enabled = true;
    public int compassWidth = 300;
    public int compassHeight = 40;
    public int yOffset = 0;
    public float degreesPerPixel = 0.5f;
    public boolean showBearing = true;
    public double opacity = 1.0;
    public float scale = 1.0f;
    
    public static CompassConfig getInstance() {
        if (INSTANCE == null) {
            INSTANCE = load();
        }
        return INSTANCE;
    }
    
    public static CompassConfig load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                return GSON.fromJson(reader, CompassConfig.class);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        CompassConfig config = new CompassConfig();
        config.save();
        return config;
    }
    
    public void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
