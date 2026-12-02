package com.example.app.service;

import javafx.scene.Parent;
import javafx.scene.Scene;

public class FontService {

    public enum Size {
        SMALL(12, "Мелкий"),
        MEDIUM(15, "Средний"),
        LARGE(18, "Крупный");

        private final int px;
        private final String label;
        Size(int px, String label) { this.px = px; this.label = label; }
        public int getPx() { return px; }
        @Override public String toString() { return label; }
    }

    private static final String KEY = "fontSize";

    private final SettingsService settings;
    private Size current;
    private Scene scene;

    public FontService(SettingsService settings) {
        this.settings = settings;
        String saved = settings.get(KEY, Size.MEDIUM.name());
        try {
            this.current = Size.valueOf(saved);
        } catch (IllegalArgumentException e) {
            this.current = Size.MEDIUM;
        }
    }

    public void setScene(Scene scene) {
        this.scene = scene;
        scene.rootProperty().addListener((obs, oldRoot, newRoot) -> {
            if (newRoot != null) applyTo(newRoot);
        });
        applyTo(scene.getRoot());
    }

    public Size getCurrent() { return current; }

    public void setSize(Size size) {
        if (size == null || size == current) return;
        current = size;
        settings.set(KEY, size.name());
        if (scene != null) applyTo(scene.getRoot());
    }

    private void applyTo(Parent root) {
        if (root == null) return;
        root.setStyle("-fx-font-size: " + current.getPx() + "px;");
    }
}