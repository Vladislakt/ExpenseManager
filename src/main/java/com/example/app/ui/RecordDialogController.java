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

public class RecordDialogController {

    @FXML private Label typeLabel;
    @FXML private TextField amountField;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<Category> categoryCombo;
    @FXML private TextArea noteField;
    @FXML private Label messageLabel;

    private AppContext context;
    private Record.Type type;
    private Record result;

    private static final int MAX_NOTE_LENGTH = 132;

    public void init(Record.Type type, AppContext context, Dialog<Record> dialog) {
        dialog.getDialogPane().getStylesheets().setAll(context.getThemeService().currentStylesheets());
        this.type = type;
        this.context = context;

        noteField.setTextFormatter(new TextFormatter<String>(change -> {
            String newText = change.getControlNewText();
            if (newText.length() > MAX_NOTE_LENGTH) return null;          // лимит длины
            if (newText.contains("\n") || newText.contains("\r")) return null;  // запрет переноса
            return change;
        }));

        typeLabel.setText(type == Record.Type.INCOME ? "Добавить доход" : "Добавить расход");

        categoryCombo.getItems().clear();
        if (type == Record.Type.INCOME) {
            categoryCombo.getItems().setAll(IncomeCategory.values());
        } else {
            categoryCombo.getItems().setAll(ExpenseCategory.values());
        }

        LocalDate defaultDate = context.getSelectedDate();
        if (defaultDate == null) defaultDate = LocalDate.now();
        datePicker.setValue(defaultDate);
        amountField.requestFocus();

        // ★ Кнопки диалога — через ButtonType, а не в FXML
        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelBtn = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().setAll(saveBtn, cancelBtn);

        // ★ Перехват OK: если валидация не прошла — не закрывать
        dialog.getDialogPane().lookupButton(saveBtn).addEventFilter(
                ActionEvent.ACTION, event -> {
                    if (!trySave()) {
                        event.consume();   // диалог остаётся открытым, ошибка в messageLabel
                    }
                });

        // ★ Результат: OK → сохранённый Record, CANCEL/крестик → null
        dialog.setResultConverter(bt -> bt == saveBtn ? result : null);
    }

    /**
     * Валидирует и сохраняет. Возвращает true, если всё ок.
     */
    private boolean trySave() {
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

        String note = noteField.getText() == null ? "" : noteField.getText().trim();
        Record record = new Record(type, amount, date, category, note);

        try {
            result = context.getRecordService().add(record);
            return true;
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
            return false;
        } catch (Exception e) {
            showError("Не удалось сохранить: " + e.getMessage());
            return false;
        }
    }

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