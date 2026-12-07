package com.example.app.ui;

import com.example.app.AppContext;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public final class UiDialogs {

    private UiDialogs() {}

    public static void info(AppContext context, String message) {
        Alert alert = create(context, Alert.AlertType.INFORMATION, message);
        apply(alert);
        alert.showAndWait();
    }

    public static void error(AppContext context, String message) {
        Alert alert = create(context, Alert.AlertType.ERROR, message);
        apply(alert);
        alert.showAndWait();
    }

    public static void warning(AppContext context, String message) {
        Alert alert = create(context, Alert.AlertType.WARNING, message);
        apply(alert);
        alert.showAndWait();
    }

    public static boolean confirm(AppContext context, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message,
                ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle("Подтвердите действие");
        alert.setHeaderText(null);
        alert.getDialogPane().getStylesheets().setAll(
                context.getThemeService().currentStylesheets());
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private static Alert create(AppContext context, Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(switch (type) {
            case CONFIRMATION -> "Подтвердите действие";
            case ERROR        -> "Ошибка";
            case WARNING      -> "Предупреждение";
            case INFORMATION  -> "Информация";
            case NONE         -> "";
        });
        alert.setHeaderText(null);
        return alert;
    }

    private static void apply(Alert alert) {
        // ★ CSS текущей темы — берём из ThemeService
        alert.getDialogPane().getStylesheets().setAll(
                ThemeHolder.currentStylesheets());
    }

    /** Маленький холдер, чтобы не тащить AppContext в каждый вызов. */
    public static final class ThemeHolder {
        private static java.util.function.Supplier<java.util.List<String>> supplier;

        public static void install(java.util.function.Supplier<java.util.List<String>> s) {
            supplier = s;
        }

        static java.util.List<String> currentStylesheets() {
            return supplier == null ? java.util.List.of() : supplier.get();
        }
    }
}