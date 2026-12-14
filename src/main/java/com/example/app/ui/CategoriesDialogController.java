package com.example.app.ui;

import com.example.app.AppContext;
import com.example.app.model.Category;
import com.example.app.model.Record;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.io.IOException;

public class CategoriesDialogController {

    @FXML private ListView<Category> incomeList;
    @FXML private ListView<Category> expenseList;

    private AppContext context;

    public static void open(AppContext context) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Настройка категорий");

        FXMLLoader loader = new FXMLLoader(CategoriesDialogController.class.getResource(
                "/com/example/app/ui/categories-dialog.fxml"));
        loader.setControllerFactory(context::createController);
        try {
            dialog.getDialogPane().setContent(loader.load());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }

        dialog.getDialogPane().getStylesheets().setAll(
                context.getThemeService().currentStylesheets());
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        CategoriesDialogController c = loader.getController();
        c.init(context, dialog);
        dialog.showAndWait();
    }

    public void init(AppContext context, Dialog<Void> dialog) {
        this.context = context;

        incomeList.setCellFactory(lv -> new CategoryCell(Record.Type.INCOME));
        expenseList.setCellFactory(lv -> new CategoryCell(Record.Type.EXPENSE));

        refresh();
    }

    private void refresh() {
        incomeList.getItems().setAll(Category.byType(Record.Type.INCOME));
        expenseList.getItems().setAll(Category.byType(Record.Type.EXPENSE));
    }

    @FXML private void onAddIncome()  { openCard(null, Record.Type.INCOME); }
    @FXML private void onAddExpense() { openCard(null, Record.Type.EXPENSE); }

    private void openCard(Category c, Record.Type type) {
        CategoryCardController.open(c, type, context, this::refresh);
    }

    // ===================== ЯЧЕЙКА СПИСКА =====================

    private class CategoryCell extends ListCell<Category> {

        private final Record.Type type;

        CategoryCell(Record.Type type) { this.type = type; }

        @Override
        protected void updateItem(Category item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
                return;
            }

            Label name = new Label(item.getName());
            HBox.setHgrow(name, Priority.ALWAYS);
            name.setMaxWidth(Double.MAX_VALUE);

            Button editBtn = new Button("🖊");
            editBtn.getStyleClass().add("icon-button");
            editBtn.setDisable(item.isBuiltin());
            editBtn.setOnAction(e -> openCard(item, type));

            Button deleteBtn = new Button("✕");
            deleteBtn.getStyleClass().addAll("icon-button", "danger-icon");
            deleteBtn.setDisable(item.isBuiltin());
            deleteBtn.setOnAction(e -> onDelete(item));

            HBox row = new HBox(8, name, editBtn, deleteBtn);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            setGraphic(row);
            context.getNavigationService().refreshCurrentView();
        }
    }

    private void onDelete(Category c) {
        long count = context.getRecordService().countByCategory(c);
        String msg = count == 0
                ? "Удалить категорию \"" + c.getName() + "\"?"
                : "Категория \"" + c.getName() + "\" используется в " + count
                + " записях. Записи будут перенесены в «Прочее». Удалить?";
        if (!UiDialogs.confirm(context, msg)) return;

        Category fallback = context.getCategoryService().fallback(c.getType());
        context.getRecordService().reassignCategory(c, fallback);
        context.getCategoryService().delete(c);
        refresh();
        context.getNavigationService().refreshCurrentView();
    }
}