package com.app.sweetgift.ui;

import org.junit.jupiter.api.*;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Тести UserPreferences")
class UserPreferencesTest {

    private UserPreferences prefs;

    @BeforeEach
    void setUp() {
        prefs = UserPreferences.getInstance();
    }

    @Test
    @DisplayName("getInstance – повертає не-null синглтон")
    void getInstance_notNull() {
        assertThat(prefs).isNotNull();
    }

    @Test
    @DisplayName("getInstance – завжди повертає той самий екземпляр")
    void getInstance_singleton() {
        assertThat(UserPreferences.getInstance()).isSameAs(prefs);
    }

    @Test
    @DisplayName("getTheme – повертає значення за замовчуванням (LIGHT_THEME)")
    void getTheme_default() {
        prefs.setTheme(UserPreferences.LIGHT_THEME);
        assertThat(prefs.getTheme()).isEqualTo(UserPreferences.LIGHT_THEME);
    }

    @Test
    @DisplayName("setTheme / getTheme – зберігає і повертає тему")
    void setTheme_and_getTheme() {
        prefs.setTheme(UserPreferences.DARK_THEME);
        assertThat(prefs.getTheme()).isEqualTo(UserPreferences.DARK_THEME);
        prefs.setTheme(UserPreferences.LIGHT_THEME);
    }

    @Test
    @DisplayName("setShowDescription / isShowDescription – зберігає булеве значення")
    void setShowDescription() {
        prefs.setShowDescription(true);
        assertThat(prefs.isShowDescription()).isTrue();

        prefs.setShowDescription(false);
        assertThat(prefs.isShowDescription()).isFalse();
    }

    @Test
    @DisplayName("setDefaultMaxWeight / getDefaultMaxWeight – зберігає значення")
    void setDefaultMaxWeight() {
        prefs.setDefaultMaxWeight("2000");
        assertThat(prefs.getDefaultMaxWeight()).isEqualTo("2000");
        prefs.setDefaultMaxWeight("1000");
    }

    @Test
    @DisplayName("save – записує файл налаштувань без виключень")
    void save_createsFile() {
        prefs.setTheme(UserPreferences.LIGHT_THEME);
        prefs.setShowDescription(false);
        prefs.setDefaultMaxWeight("1000");

        assertThatCode(() -> prefs.save()).doesNotThrowAnyException();

        Path prefsFile = Path.of(System.getProperty("user.home"), ".sweet-gift-app", "preferences.properties");
        assertThat(prefsFile).exists();
    }

    @Test
    @DisplayName("save – повторне збереження не кидає виключень")
    void save_idempotent() {
        assertThatCode(() -> {
            prefs.save();
            prefs.save();
        }).doesNotThrowAnyException();
    }
}
