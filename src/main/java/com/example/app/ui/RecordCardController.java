package com.example.app.ui;

import com.example.app.AppContext;
import com.example.app.model.Category;
import com.example.app.model.ExpenseCategory;
import com.example.app.model.IncomeCategory;
import com.example.app.model.Record;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RecordCardController {

    @FXML private Label typeLabel;
    @FXML private TextField amountField;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<Category> categoryCombo;
    @FXML private TextArea noteField;
    @FXML private Label messageLabel;

    private static final int MAX_NOTE_LENGTH = 132;

    private AppContext context;
    private Record record;
    private boolean deleted;

    /** Вызывается перед показом диалога. */
    public void init(Record record, AppContext context, Dialog<Record> dialog) {
        dialog.getDialogPane().getStylesheets().setAll(context.getThemeService().currentStylesheets());
        this.record = record;
        this.context = context;

        noteField.setTextFormatter(new TextFormatter<String>(change -> {
            String newText = change.getControlNewText();
            if (newText.length() > MAX_NOTE_LENGTH) return null;          // лимит длины
            if (newText.contains("\n") || newText.contains("\r")) return null;  // запрет переноса
            return change;
        }));

        typeLabel.setText(record.getType() == Record.Type.INCOME
                ? "Доход №" + record.getId()
                : "Расход №" + record.getId());

        categoryCombo.getItems().clear();
        if (record.getType() == Record.Type.INCOME) {
            categoryCombo.getItems().setAll(IncomeCategory.values());
        } else {
            categoryCombo.getItems().setAll(ExpenseCategory.values());
        }

        amountField.setText(record.getAmount().toPlainString());
        datePicker.setValue(record.getDate());
        categoryCombo.setValue(record.getCategory());
        noteField.setText(record.getNote());
        clearMessage();

        // Кнопки диалога: Сохранить / Удалить / Отмена
        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        ButtonType deleteBtn = new ButtonType("Удалить", ButtonBar.ButtonData.LEFT);
        ButtonType cancelBtn = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().setAll(deleteBtn, saveBtn, cancelBtn);

        // Перехват нажатия OK: если валидация не прошла — не закрывать диалог
        dialog.getDialogPane().lookupButton(saveBtn).addEventFilter(
                ActionEvent.ACTION, event -> {
                    if (!tryApplyChanges()) {
                        event.consume();   // ← диалог не закроется
                    }
                });

        // Перехват удаления: спрашиваем подтверждение, удаляем, закрываем
        dialog.getDialogPane().lookupButton(deleteBtn).addEventFilter(
                ActionEvent.ACTION, event -> {
                    event.consume();   // сами закроем, если подтвердят
                    if (confirmDelete()) {
                        try {
                            context.getRecordService().delete(record);
                            deleted = true;
                            dialog.setResult(null);
                            dialog.close();
                        } catch (Exception e) {
                            showError("Не удалось удалить: " + e.getMessage());
                        }
                    }
                });

        // Результат: OK → record (изменения уже применены в tryApplyChanges),
        // CANCEL/крестик → null
        dialog.setResultConverter(bt -> {
            if (bt == saveBtn) return record;
            return null;
        });
    }

    public boolean isDeleted() {
        return deleted;
    }

    /**
     * Валидирует поля и применяет изменения к record.
     * Возвращает true, если всё ок; false — если есть ошибки (показаны в messageLabel).
     */
    private boolean tryApplyChanges() {
        clearMessage();

        BigDecimal amount;
        try {
            amount = parseAmount(amountField.getText());
        } catch (IllegalArgumentException e) {
            showError("Сумма должна быть числом");
            return false;
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            showError("Сумма должна быть положительной");
            return false;
        }

        LocalDate date = datePicker.getValue();
        if (date == null) {
            showError("Укажите дату");
            return false;
        }

        Category category = categoryCombo.getValue();
        if (category == null) {
            showError("Выберите категорию");
            return false;
        }

        record.setAmount(amount);
        record.setDate(date);
        record.setCategory(category);
        record.setNote(noteField.getText() == null ? "" : noteField.getText().trim());

        try {
            context.getRecordService().update(record);
            return true;
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
            return false;
        } catch (Exception e) {
            showError("Не удалось сохранить: " + e.getMessage());
            return false;
        }
    }

    private boolean confirmDelete() {
        return UiDialogs.confirm(context, "Удалить запись №" + record.getId() + "?");
    }

    // --- хелперы ---

    private BigDecimal parseAmount(String text) {
        if (text == null || text.isBlank()) return null;
        try {
            String cleaned = text.trim().replace(" ", "").replace(',', '.');
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Не число: " + text);
        }
    }

    private void showError(String message) {
        messageLabel.getStyleClass().removeAll("message-ok", "message-error");
        messageLabel.getStyleClass().add("message-error");
        messageLabel.setText(message);
    }

    private void clearMessage() {
        messageLabel.setText("");
        messageLabel.getStyleClass().removeAll("message-ok", "message-error");
    }
}