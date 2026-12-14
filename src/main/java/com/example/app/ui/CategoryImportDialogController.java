package com.example.app.ui;

import com.example.app.AppContext;
import com.example.app.model.Category;
import com.example.app.model.CategoryDecision;
import com.example.app.model.UnknownCategory;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import com.example.app.model.Record;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.io.IOException;
import java.util.List;

public class CategoryImportDialogController {

    @FXML private Label titleLabel;
    @FXML private Label existingHint;
    @FXML private ListView<Category> existingList;
    @FXML private Label newHint;
    @FXML private TextField nameField;

    private Record.Type type;
    private CategoryDecision decision;

    public static CategoryDecision open(UnknownCategory unknown,
                                        List<Category> existing,
                                        AppContext context) {
        Dialog<CategoryDecision> dialog = new Dialog<>();
        dialog.setTitle("Импорт категории");

        FXMLLoader loader = new FXMLLoader(CategoryImportDialogController.class.getResource(
                "/com/example/app/ui/category-import-dialog.fxml"));
        loader.setControllerFactory(context::createController);
        try {
            dialog.getDialogPane().setContent(loader.load());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }

        dialog.getDialogPane().getStylesheets().setAll(
                context.getThemeService().currentStylesheets());

        CategoryImportDialogController c = loader.getController();
        c.init(unknown, existing, dialog);

        dialog.showAndWait();
        return c.decision != null ? c.decision : new CategoryDecision.Skip();
    }

    private void init(UnknownCategory unknown, List<Category> existing,
                      Dialog<CategoryDecision> dialog) {
        this.type = unknown.type();

        titleLabel.setText("Категория \"" + unknown.displayName() + "\" ("
                + (unknown.type() == Record.Type.EXPENSE ? "расход" : "доход")
                + ") не найдена");

        // Список совпадений
        existingList.getItems().setAll(existing);
        boolean hasMatches = !existing.isEmpty();
        existingList.setVisible(hasMatches);
        existingList.setManaged(hasMatches);
        existingHint.setVisible(hasMatches);
        existingHint.setManaged(hasMatches);

        // Поле новой категории
        nameField.setText(unknown.displayName());
        nameField.setTextFormatter(new TextFormatter<String>(change -> {
            String t = change.getControlNewText();
            return t.length() <= Category.MAX_NAME_LENGTH && !t.contains("\n") ? change : null;
        }));

        if (!hasMatches) {
            newHint.setText("Введите название новой категории:");
        } else {
            newHint.setText("Или создайте новую категорию с названием:");
        }

        // Кнопки
        ButtonType useBtn  = new ButtonType("Использовать выбранную", ButtonBar.ButtonData.OK_DONE);
        ButtonType newBtn  = new ButtonType("Создать новую", ButtonBar.ButtonData.OTHER);
        ButtonType skipBtn = new ButtonType("Пропустить", ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().setAll(useBtn, newBtn, skipBtn);

        // Доступность кнопок
        Node useNode = dialog.getDialogPane().lookupButton(useBtn);
        useNode.setDisable(!hasMatches || existingList.getSelectionModel().getSelectedItem() == null);
        existingList.getSelectionModel().selectedItemProperty().addListener(
                (o, a, b) -> useNode.setDisable(b == null));

        Node newNode = dialog.getDialogPane().lookupButton(newBtn);
        newNode.setDisable(nameField.getText().isBlank());
        nameField.textProperty().addListener((o, a, b) ->
                newNode.setDisable(b == null || b.isBlank()));

        // Результат
        dialog.setResultConverter(bt -> {
            if (bt == useBtn) {
                Category sel = existingList.getSelectionModel().getSelectedItem();
                if (sel != null) decision = new CategoryDecision.UseExisting(sel);
            } else if (bt == newBtn) {
                String name = nameField.getText();
                if (name != null && !name.isBlank()) {
                    decision = new CategoryDecision.CreateNew(name.trim(), type);
                }
            } else {
                decision = new CategoryDecision.Skip();
            }
            return decision;
        });
    }
}