package com.example.app.ui;

import com.example.app.AppContext;
import com.example.app.model.Record;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class WorkSidebarController {

    @FXML private Label periodLabel;
    @FXML private Label incomeTotalLabel;
    @FXML private Label expenseTotalLabel;
    @FXML private Label profitLabel;
    @FXML private Label recordsCountLabel;

    private AppContext context;
    private WorkController workController;

    private static final DateTimeFormatter MONTH_FMT =
            DateTimeFormatter.ofPattern("LLLL yyyy", Locale.forLanguageTag("ru"));
    private static final NumberFormat MONEY =
            NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU"));

    static {
        MONEY.setMinimumFractionDigits(2);
        MONEY.setMaximumFractionDigits(2);
    }

    public void init(AppContext context) {
        this.context = context;
        // Начальное состояние — пусто, вид сам выставит при загрузке
        periodLabel.setText("—");
        incomeTotalLabel.setText("0,00");
        expenseTotalLabel.setText("0,00");
        profitLabel.setText("0,00");
        recordsCountLabel.setText("—");
    }

    public void setWorkController(WorkController workController) {
        this.workController = workController;
    }

    // ===================== ОБНОВЛЕНИЕ ИНФОРМАЦИИ =====================

    /** Итоги за месяц (для вида «Календарь»). */
    public void refreshInfoForMonth(YearMonth month) {
        if (month == null) return;

        BigDecimal income  = context.getRecordService().totalByTypeAndMonth(Record.Type.INCOME, month);
        BigDecimal expense = context.getRecordService().totalByTypeAndMonth(Record.Type.EXPENSE, month);

        periodLabel.setText(capitalize(month.format(MONTH_FMT)));   // «Декабрь 2026»
        incomeTotalLabel.setText(MONEY.format(income));
        expenseTotalLabel.setText(MONEY.format(expense));
        profitLabel.setText(MONEY.format(income.subtract(expense)));
        recordsCountLabel.setText(String.valueOf(
                countRecordsForMonth(month)));
    }

    private int countRecordsForMonth(YearMonth month) {
        int n = 0;
        for (Record r : context.getRecordService().getAll()) {
            if (YearMonth.from(r.getDate()).equals(month)) n++;
        }
        return n;
    }

    /**
     * Итоги по произвольному списку записей (для вида «Список» с фильтрами).
     * Считает суммы прямо по переданному списку — не зависит от месяца.
     */
    public void refreshInfoForRecords(Iterable<Record> records) {
        BigDecimal income  = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        int count = 0;

        for (Record r : records) {
            if (r.getType() == Record.Type.INCOME) income = income.add(r.getAmount());
            else                                   expense = expense.add(r.getAmount());
            count++;
        }

        periodLabel.setText("Текущий список");                       // ★ фиксированный текст
        incomeTotalLabel.setText(MONEY.format(income));
        expenseTotalLabel.setText(MONEY.format(expense));
        profitLabel.setText(MONEY.format(income.subtract(expense)));
        recordsCountLabel.setText(String.valueOf(count));
    }

    private void setInfo(YearMonth month, BigDecimal income, BigDecimal expense) {
        periodLabel.setText(capitalize(month.format(MONTH_FMT)));
        incomeTotalLabel.setText(MONEY.format(income));
        expenseTotalLabel.setText(MONEY.format(expense));
        profitLabel.setText(MONEY.format(income.subtract(expense)));
        recordsCountLabel.setText("—");
    }

    /** Пересчитать по текущему виду (если вид знает, что показать). */
    public void refreshCurrent() {
        if (workController != null) {
            workController.refreshCurrentViewInfo();
        }
    }

    // ===================== ДЕЙСТВИЯ =====================

    @FXML
    private void onChooseDisplay() {
        if (workController != null) workController.openChooseDisplayDialog();
    }

    @FXML
    private void onAddIncome() {
        openRecordDialog(Record.Type.INCOME);
    }

    @FXML
    private void onAddExpense() {
        openRecordDialog(Record.Type.EXPENSE);
    }

    @FXML
    private void onBackToMain() {
        context.getNavigationService().showMain();
    }

    // ===================== ЭКСПОРТ/ИМПОРТ =====================

    @FXML
    private void onExportXml() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Экспорт записей в XML");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("XML", "*.xml"));
        fc.setInitialFileName("records-backup.xml");
        File file = fc.showSaveDialog(null);
        if (file == null) return;
        try {
            context.getXmlBackupService().exportToXml(file);
            info("Экспорт завершён: " + file.getName());
        } catch (Exception e) {
            error("Ошибка экспорта: " + e.getMessage());
        }
    }

    @FXML
    private void onImportXml() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("XML", "*.xml"));
        File file = fc.showOpenDialog(null);
        if (file == null) return;

        if (!UiDialogs.confirm(context,
                "Все текущие записи будут удалены и заменены данными из файла. Продолжить?")) return;

        try {
            context.getXmlBackupService().importFromXml(file, unknown -> {
                javafx.scene.control.TextInputDialog input =
                        new javafx.scene.control.TextInputDialog(unknown.originalId());
                input.setTitle("Неизвестная категория");
                input.setHeaderText("Категория \"" + unknown.originalId()
                        + "\" не найдена. Введите название для новой категории:");
                input.getDialogPane().getStylesheets().setAll(
                        context.getThemeService().currentStylesheets());
                var name = input.showAndWait();
                if (name.isEmpty() || name.get().isBlank()) return null;   // fallback
                try {
                    return context.getCategoryService().create(name.get().trim(), unknown.type());
                } catch (IllegalArgumentException e) {
                    return null;   // fallback
                }
            });
            UiDialogs.info(context, "Импорт завершён: " + file.getName());
            refreshCurrent();
        } catch (Exception e) {
            UiDialogs.error(context, "Ошибка импорта: " + e.getMessage());
        }
    }

    // ===================== ДИАЛОГ ДОБАВЛЕНИЯ =====================

    private void openRecordDialog(Record.Type type) {
        Dialog<Record> dialog = new Dialog<>();
        dialog.setTitle(type == Record.Type.INCOME ? "Добавить доход" : "Добавить расход");

        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/com/example/app/ui/record-dialog.fxml"));
        loader.setControllerFactory(context::createController);
        try {
            dialog.getDialogPane().setContent(loader.load());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }

        RecordDialogController c = loader.getController();
        c.init(type, context, dialog);

        dialog.showAndWait().ifPresent(record -> {
            // Запись добавлена в сервис и в ObservableList.
            // Вид сам обновится (FilteredList/таблица), а итоги — пересчитать:
            refreshCurrent();
        });
    }

    // ===================== ХЕЛПЕРЫ =====================

    private static int count(Iterable<Record> records) {
        int n = 0;
        for (Record ignored : records) n++;
        return n;
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private void info(String msg) {
        UiDialogs.info(context, msg);
    }

    private void error(String msg) {
        UiDialogs.error(context, msg);
    }

    public void refreshInfoForPeriod(LocalDate from, LocalDate to) {
        if (from == null || to == null) return;

        BigDecimal income  = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        int count = 0;

        for (Record r : context.getRecordService().getAll()) {
            LocalDate d = r.getDate();
            if (!d.isBefore(from) && !d.isAfter(to)) {
                if (r.getType() == Record.Type.INCOME) income  = income.add(r.getAmount());
                else                                   expense = expense.add(r.getAmount());
                count++;
            }
        }

        periodLabel.setText(formatShort(from) + " –\n" + formatShort(to));
        incomeTotalLabel.setText(MONEY.format(income));
        expenseTotalLabel.setText(MONEY.format(expense));
        profitLabel.setText(MONEY.format(income.subtract(expense)));
        recordsCountLabel.setText(String.valueOf(count));
    }

    private static String formatShort(LocalDate d) {
        return d.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    @FXML
    private void onCategoriesSettings() {
        CategoriesDialogController.open(context);
    }
}