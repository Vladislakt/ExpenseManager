package com.example.app;

import com.example.app.ui.UiDialogs;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.Locale;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        Locale.setDefault(Locale.forLanguageTag("ru-RU"));
        AppContext context = new AppContext();
        context.init();

        // ★ Ставим поставщика CSS для всех Alert/Dialog
        UiDialogs.ThemeHolder.install(
                () -> context.getThemeService().currentStylesheets());

        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
        stage.setMinWidth(1400);
        stage.setMinHeight(900);
        stage.setWidth(1600);
        stage.setHeight(920);
        stage.setMaxWidth(visualBounds.getWidth());
        stage.setMaxHeight(visualBounds.getHeight());

        context.getNavigationService().setStage(stage);
        context.getNavigationService().showMain();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}