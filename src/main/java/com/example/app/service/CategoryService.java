package com.example.app.service;

import com.example.app.model.Category;
import com.example.app.model.Record;

public class CategoryService {

    private final SettingsService settings;

    public CategoryService(SettingsService settings) {
        this.settings = settings;
    }

    // ===================== ЗАГРУЗКА/СОХРАНЕНИЕ =====================

    public void loadCustom() {
        String raw = settings.get("custom.categories", "");
        if (raw == null || raw.isBlank()) return;

        for (String entry : raw.split(";")) {
            String[] parts = entry.split(":", 3);
            if (parts.length != 3) continue;
            String id = parts[0];
            String name = parts[1];
            Record.Type type;
            try {
                type = Record.Type.valueOf(parts[2]);
            } catch (IllegalArgumentException e) {
                continue;
            }
            if (Category.byId(id) == null) {
                Category.register(new Category(id, name, type, false));
            }
        }
    }

    public void saveCustom() {
        StringBuilder sb = new StringBuilder();
        for (Category c : Category.all()) {
            if (c.isBuiltin()) continue;
            if (sb.length() > 0) sb.append(";");
            sb.append(c.getId()).append(":")
                    .append(c.getName()).append(":")
                    .append(c.getType().name());
        }
        settings.set("custom.categories", sb.toString());
    }

    // ===================== CRUD =====================

    public Category create(String name, Record.Type type) {
        validateName(name);
        String id = "custom_" + System.currentTimeMillis();
        Category c = new Category(id, name.trim(), type, false);
        Category.register(c);
        saveCustom();
        return c;
    }

    public void update(Category c, String newName) {
        if (c.isBuiltin()) throw new IllegalArgumentException("Базовую категорию нельзя редактировать");
        validateName(newName);
        c.setName(newName.trim());
        saveCustom();
    }

    public void delete(Category c) {
        if (c.isBuiltin()) throw new IllegalArgumentException("Базовую категорию нельзя удалить");
        Category.unregister(c);
        saveCustom();
    }

    public Category fallback(Record.Type type) {
        return type == Record.Type.EXPENSE ? Category.OTHER_EXPENSE : Category.OTHER_INCOME;
    }

    public Category findById(String id) {
        return Category.byId(id);
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название не может быть пустым");
        }
        if (name.contains(";") || name.contains(":") || name.contains("=")) {
            throw new IllegalArgumentException("Название не может содержать ; : =");
        }
        if (name.length() > 50) {
            throw new IllegalArgumentException("Название слишком длинное (макс. 50)");
        }
    }
}