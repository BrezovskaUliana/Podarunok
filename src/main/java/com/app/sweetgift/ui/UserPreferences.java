package com.app.sweetgift.ui;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/**
 * Зберігає та завантажує налаштування користувача (тема, шрифт, відображення).
 * Файл налаштувань зберігається у ~/.sweet-gift-app/preferences.properties.
 */
public class UserPreferences {
    private static final Logger log = LoggerFactory.getLogger(UserPreferences.class);
    private static UserPreferences instance;

    private static final Path PREFS_FILE = Path.of(
            System.getProperty("user.home"), ".sweet-gift-app", "preferences.properties");

    public static final String LIGHT_THEME = "Стандартна (світла)";
    public static final String DARK_THEME  = "Темна";

    private static final String KEY_THEME              = "ui.theme";
    private static final String KEY_SHOW_DESCRIPTION   = "ui.showDescription";
    private static final String KEY_DEFAULT_MAX_WEIGHT = "gift.defaultMaxWeight";

    private final Properties props = new Properties();

    private UserPreferences() { load(); }

    public static synchronized UserPreferences getInstance() {
        if (instance == null) instance = new UserPreferences();
        return instance;
    }

    public String  getTheme()              { return props.getProperty(KEY_THEME, LIGHT_THEME); }
    public void    setTheme(String v)      { props.setProperty(KEY_THEME, v); }

    public boolean isShowDescription()            { return Boolean.parseBoolean(props.getProperty(KEY_SHOW_DESCRIPTION, "false")); }
    public void    setShowDescription(boolean v)  { props.setProperty(KEY_SHOW_DESCRIPTION, String.valueOf(v)); }

    public String  getDefaultMaxWeight()          { return props.getProperty(KEY_DEFAULT_MAX_WEIGHT, "1000"); }
    public void    setDefaultMaxWeight(String v)  { props.setProperty(KEY_DEFAULT_MAX_WEIGHT, v); }

    public void save() {
        try {
            Files.createDirectories(PREFS_FILE.getParent());
            try (OutputStream out = Files.newOutputStream(PREFS_FILE)) {
                props.store(out, "Sweet Gift App Preferences");
            }
            log.info("Налаштування збережено: {}", PREFS_FILE);
        } catch (IOException e) {
            log.warn("Не вдалося зберегти налаштування: {}", e.getMessage());
        }
    }

    private void load() {
        if (!Files.exists(PREFS_FILE)) return;
        try (InputStream in = Files.newInputStream(PREFS_FILE)) {
            props.load(in);
        } catch (IOException e) {
            log.warn("Не вдалося завантажити налаштування: {}", e.getMessage());
        }
    }
}
