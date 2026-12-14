package com.example.app.ui;

import com.example.app.AppContext;
import com.example.app.model.Category;
import com.example.app.model.Record;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;

import java.io.IOException;

public class CategoryCardController {
    private static final int MAX_CATEGORY_NAME_LENGTH = 25;

    @FXML private Label titleLabel;
    @FXML private TextField nameField;
    @FXML private Label messageLabel;

    private AppContext context;
    private Category category;          // null — создание
    private Record.Type type;
    private Runnable onChanged;

    public static void open(Category category, Record.Type type,
                            AppContext context, Runnable onChanged) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(category == null ? "Новая категория" : "Категория");

        FXMLLoader loader = new FXMLLoader(CategoryCardController.class.getResource(
                "/com/example/app/ui/category-card-dialog.fxml"));
        loader.setControllerFactory(context::createController);
        try {
            dialog.getDialogPane().setContent(loader.load());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }

        dialog.getDialogPane().getStylesheets().setAll(
                context.getThemeService().currentStylesheets());

        CategoryCardController c = loader.getController();
        c.init(category, type, context, dialog, onChanged);
        dialog.showAndWait();
    }

    public void init(Category category, Record.Type type, AppContext context,
                     Dialog<Void> dialog, Runnable onChanged) {
        this.category = category;
        this.type = type;
        this.context = context;
        this.onChanged = onChanged;

        titleLabel.setText(category == null ? "Новая категория" : "Редактирование");
        if (category != null) nameField.setText(category.getName());
        nameField.requestFocus();
        nameField.setTextFormatter(new TextFormatter<String>(change -> {
            String newText = change.getControlNewText();
            if (newText.length() > MAX_CATEGORY_NAME_LENGTH) return null;
            if (newText.contains("\n") || newText.contains("\r")) return null;
            return change;
        }));

        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelBtn = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().setAll(saveBtn, cancelBtn);

        dialog.getDialogPane().lookupButton(saveBtn).addEventFilter(ActionEvent.ACTION, e -> {
            if (!trySave()) e.consume();
        });
    }

    private boolean trySave() {
        clearMessage();
        String name = nameField.getText();
        try {
            if (category == null) {
                context.getCategoryService().create(name, type);
            } else {
                context.getCategoryService().update(category, name);
            }
            if (onChanged != null) onChanged.run();
            return true;
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
            return false;
        }
    }

    private void showError(String msg) {
        messageLabel.getStyleClass().removeAll("message-ok", "message-error");
        messageLabel.getStyleClass().add("message-error");
        messageLabel.setText(msg);
    }

    private void clearMessage() {
        messageLabel.setText("");
        messageLabel.getStyleClass().removeAll("message-ok", "message-error");
    }
}