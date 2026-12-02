package com.example.app.service;

import java.io.*;
import java.util.Properties;

public class SettingsService {

    private final File file;
    private final Properties props = new Properties();

    public SettingsService(File file) {
        this.file = file;
        load();
    }

    private void load() {
        if (file.exists()) {
            try (InputStream in = new FileInputStream(file)) {
                props.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("Не удалось прочитать настройки", e);
            }
        }
    }

    public void save() {
        try (OutputStream out = new FileOutputStream(file)) {
            props.store(out, "ExpenseManager settings");
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось сохранить настройки", e);
        }
    }

    public String get(String key, String def) {
        return props.getProperty(key, def);
    }

    public void set(String key, String value) {
        props.setProperty(key, value);
        save();
    }

    public boolean getBoolean(String key, boolean def) {
        return Boolean.parseBoolean(props.getProperty(key, String.valueOf(def)));
    }

    public void setBoolean(String key, boolean value) {
        set(key, String.valueOf(value));
    }
}