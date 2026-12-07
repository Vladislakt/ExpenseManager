package com.example.app;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class AppInfo {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = AppInfo.class.getResourceAsStream("/com/example/app/app-info.properties")) {
            if (in != null) PROPS.load(in);
        } catch (IOException _) {
        }
    }

    private AppInfo() {}

    public static String getVersion() {
        return PROPS.getProperty("app.version", "dev");
    }

    public static String getName() {
        return PROPS.getProperty("app.name", "ExpenseManager");
    }
}