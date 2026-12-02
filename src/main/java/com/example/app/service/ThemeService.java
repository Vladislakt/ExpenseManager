package com.example.app.service;

import javafx.scene.Scene;

import java.util.List;

public class ThemeService {

    public enum Theme {
        LIGHT("Светлая"),
        DARK("Тёмная"),
        BLUE("Оттенки голубого"),
        PINK("Оттенки розового"),
        GRADIENT("Градиент");

        private final String displayName;
        Theme(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
        @Override public String toString() { return displayName; }
    }

    private static final String BASE_CSS = "/com/example/app/ui/styles.css";

    private static final String LIGHT_CSS    = "/com/example/app/ui/theme-light.css";
    private static final String DARK_CSS     = "/com/example/app/ui/theme-dark.css";
    private static final String BLUE_CSS     = "/com/example/app/ui/theme-blue.css";
    private static final String PINK_CSS     = "/com/example/app/ui/theme-pink.css";
    private static final String GRADIENT_CSS = "/com/example/app/ui/theme-gradient.css";

    private static final String KEY_THEME = "theme";

    private final SettingsService settings;
    private Theme current;
    private Scene scene;

    public ThemeService(SettingsService settings) {
        this.settings = settings;
        String saved = settings.get(KEY_THEME, Theme.LIGHT.name());
        try {
            this.current = Theme.valueOf(saved);
        } catch (IllegalArgumentException e) {
            this.current = Theme.LIGHT;
        }
    }

    public void setScene(Scene scene) {
        this.scene = scene;
        apply(current);
    }

    public Theme getCurrent() { return current; }

    public void setTheme(Theme theme) {
        if (theme == null || theme == current) return;
        this.current = theme;
        settings.set(KEY_THEME, theme.name());
        apply(theme);
    }

    /** CSS текущей темы — для подключения в DialogPane. */
    public List<String> currentStylesheets() {
        return List.of(url(BASE_CSS), url(themeCss(current)));
    }

    private void apply(Theme theme) {
        if (scene == null) return;
        scene.getStylesheets().setAll(url(BASE_CSS), url(themeCss(theme)));
    }

    private String themeCss(Theme theme) {
        return switch (theme) {
            case LIGHT    -> LIGHT_CSS;
            case DARK     -> DARK_CSS;
            case BLUE     -> BLUE_CSS;
            case PINK     -> PINK_CSS;
            case GRADIENT -> GRADIENT_CSS;
        };
    }

    private String url(String path) {
        var res = getClass().getResource(path);
        if (res == null) throw new IllegalStateException("Не найден CSS: " + path);
        return res.toExternalForm();
    }
}