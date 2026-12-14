package com.example.app.service;

import com.example.app.AppContext;
import com.example.app.ui.CalendarViewController;
import com.example.app.ui.ListViewController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class NavigationService {

    private final AppContext context;
    private final ThemeService themeService;
    private final FontService fontService;
    private Stage stage;
    private Object currentViewController;



    public NavigationService(AppContext context) {
        this.context = context;
        this.themeService = context.getThemeService();
        this.fontService = context.getFontService();
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void showMain()     { switchScene("/com/example/app/ui/main-view.fxml"); }
    public void showWork()     { switchScene("/com/example/app/ui/work-view.fxml"); }
    public void showSettings() { switchScene("/com/example/app/ui/settings-view.fxml"); }

    private void switchScene(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            loader.setControllerFactory(context::createController);
            Parent root = loader.load();

            Scene scene = stage.getScene();
            if (scene == null) {
                javafx.geometry.Rectangle2D bounds = javafx.stage.Screen.getPrimary().getVisualBounds();
                double width  = Math.min(1600, bounds.getWidth()  * 0.95);
                double height = Math.min(920,  bounds.getHeight() * 0.95);
                scene = new Scene(root, width, height);
                stage.setScene(scene);
                stage.setMinWidth(Math.min(1280, bounds.getWidth()  * 0.9));
                stage.setMinHeight(Math.min(800, bounds.getHeight() * 0.9));
                stage.setMaxWidth(bounds.getWidth());
                stage.setMaxHeight(bounds.getHeight());
                stage.centerOnScreen();
                themeService.setScene(scene);
                fontService.setScene(scene);
            } else {
                scene.setRoot(root);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось загрузить " + fxmlPath, e);
        }
    }

    public void refreshCurrentView() {
        if (currentViewController instanceof CalendarViewController cv) cv.refreshInfo();
        else if (currentViewController instanceof ListViewController lv) {
            lv.refreshInfo();
            lv.refreshTable();
        }
    }
}