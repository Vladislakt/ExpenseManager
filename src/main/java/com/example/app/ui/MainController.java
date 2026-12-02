package com.example.app.ui;

import com.example.app.AppContext;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;

public class MainController {

    private final AppContext context;

    public MainController(AppContext context) {
        this.context = context;
    }

    @FXML
    public void initialize() {
        // пока пусто
    }

    @FXML
    private void onStartWork() {
        context.getNavigationService().showWork();
    }

    @FXML
    private void onSettings() {
        context.getNavigationService().showSettings();
    }

    @FXML
    private void onAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("О программе");
        alert.setHeaderText("ExpenseManager");
        alert.setContentText("Менеджер трат.\n" +
                "Версия 1.0\n" +
                "© 2026");
        alert.showAndWait();
    }

    @FXML
    private void onExit() {
        Platform.exit();
    }
}