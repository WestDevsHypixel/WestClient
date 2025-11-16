package com.westclient.setup;

import java.io.*;
import java.util.*;

public class ThemesConfig {
    
    // Default themes section - can have multiple default themes
    public static class DefaultTheme {
        public String name;
        public int primaryColor;    // Replaces 2a2a2a (PANEL_BORDER)
        public int secondaryColor;  // Replaces 1a1a1a (PANEL_BG)
        public int accentColor;      // Replaces 535353
        
        public DefaultTheme(String name, int primary, int secondary, int accent) {
            this.name = name;
            this.primaryColor = primary;
            this.secondaryColor = secondary;
            this.accentColor = accent;
        }
    }
    
    // Default themes - can add multiple here
    public static final List<DefaultTheme> DEFAULT_THEMES = Arrays.asList(
        new DefaultTheme("Grey Default", 0xFF2A2A2A, 0xFF1A1A1A, 0xFF535353),
        new DefaultTheme("Blue Default", 0xFF2A3A5A, 0xFF1A2A3A, 0xFF4A6A9A),
        new DefaultTheme("Dark Default", 0xFF1A1A1A, 0xFF0F0F0F, 0xFF3A3A3A)
    );
    
    // Preset themes (non-default)
    public static class PresetTheme {
        public String name;
        public int primaryColor;
        public int secondaryColor;
        public int accentColor;
        
        public PresetTheme(String name, int primary, int secondary, int accent) {
            this.name = name;
            this.primaryColor = primary;
            this.secondaryColor = secondary;
            this.accentColor = accent;
        }
    }
    
    // Preset themes
    public static final List<PresetTheme> PRESET_THEMES = Arrays.asList(
        new PresetTheme("Grey", 0xFF2A2A2A, 0xFF1A1A1A, 0xFF535353),
        new PresetTheme("Blue", 0xFF2A3A5A, 0xFF1A2A3A, 0xFF4A6A9A),
        new PresetTheme("Red", 0xFF5A2A2A, 0xFF3A1A1A, 0xFF9A4A4A),
        new PresetTheme("Purple", 0xFF4A2A5A, 0xFF2A1A3A, 0xFF7A4A9A),
        new PresetTheme("Halloween", 0xFF5A3A1A, 0xFF2A1A0A, 0xFF9A6A2A),
        new PresetTheme("Christmas", 0xFF2A5A2A, 0xFF1A3A1A, 0xFF4A9A4A)
    );
    
    // Load active default theme name from config file
    public static String loadActiveDefaultTheme(File configDir) {
        File themesConfigFile = new File(configDir, "themes.properties");
        if (themesConfigFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(themesConfigFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                    if (line.startsWith("activeDefaultTheme=")) {
                        String themeName = line.substring("activeDefaultTheme=".length()).trim();
                        // Verify theme exists in default themes
                        for (DefaultTheme theme : DEFAULT_THEMES) {
                            if (theme.name.equals(themeName)) {
                                return themeName;
                            }
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        // Default to first default theme
        return DEFAULT_THEMES.get(0).name;
    }
    
    // Save active default theme name to config file
    public static void saveActiveDefaultTheme(File configDir, String themeName) {
        File themesConfigFile = new File(configDir, "themes.properties");
        try (FileWriter writer = new FileWriter(themesConfigFile)) {
            writer.write("# WestClient Themes Configuration\n");
            writer.write("# Generated automatically - do not edit manually\n\n");
            writer.write("# Active default theme (must be one of the default themes)\n");
            writer.write("activeDefaultTheme=" + themeName + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    // Get default theme by name
    public static DefaultTheme getDefaultTheme(String name) {
        for (DefaultTheme theme : DEFAULT_THEMES) {
            if (theme.name.equals(name)) {
                return theme;
            }
        }
        return DEFAULT_THEMES.get(0);  // Return first default if not found
    }
    
    // Get preset theme by name
    public static PresetTheme getPresetTheme(String name) {
        for (PresetTheme theme : PRESET_THEMES) {
            if (theme.name.equals(name)) {
                return theme;
            }
        }
        return null;
    }
}



