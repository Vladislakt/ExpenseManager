package com.example.app.ui;

import com.example.app.AppContext;
import com.example.app.model.Category;
import com.example.app.model.Record;
import com.example.app.service.RecordService;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Predicate;

public class ListViewController {

    public enum TypeFilter {
        ALL("Все"),
        INCOME("Только доходы"),
        EXPENSE("Только расходы");

        private final String label;
        TypeFilter(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    @FXML private TableView<Record> recordTable;
    @FXML private TableColumn<Record, LocalDate> dateColumn;
    @FXML private TableColumn<Record, Record.Type> typeColumn;
    @FXML private TableColumn<Record, Category> categoryColumn;
    @FXML private TableColumn<Record, BigDecimal> amountColumn;
    @FXML private TableColumn<Record, String> noteColumn;

    @FXML private ComboBox<TypeFilter> typeFilter;
    @FXML private DatePicker dateFromPicker;
    @FXML private DatePicker dateToPicker;
    @FXML private TextField amountFromField;
    @FXML private TextField amountToField;

    private AppContext context;
    private WorkSidebarController sidebar;
    private RecordService service;
    private FilteredList<Record> filtered;

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final NumberFormat MONEY =
            NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU"));

    static {
        MONEY.setMinimumFractionDigits(2);
        MONEY.setMaximumFractionDigits(2);
    }

    // ===================== ИНИЦИАЛИЗАЦИЯ =====================

    /** Вызывается из WorkController после загрузки FXML. */
    public void init(AppContext context, WorkSidebarController sidebar) {
        this.context = context;
        this.sidebar = sidebar;
        this.service = context.getRecordService();

        // Фильтр типа
        typeFilter.getItems().setAll(TypeFilter.values());
        typeFilter.getSelectionModel().select(TypeFilter.ALL);

        // Колонки
        setupColumns();

        // FilteredList поверх всех записей — один раз
        filtered = new FilteredList<>(service.getAll(), r -> true);
        recordTable.setItems(filtered);

        // Двойной клик — карточка
        recordTable.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                Record selected = recordTable.getSelectionModel().getSelectedItem();
                if (selected != null) openRecordCard(selected);
            }
        });

        // Итоги по текущему списку
        refreshInfo();
    }

    private void setupColumns() {
        // Дата
        dateColumn.setCellValueFactory(c -> c.getValue().dateProperty());
        dateColumn.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : context.getFormatService().formatDate(item));
            }
        });

        // Тип
        typeColumn.setCellValueFactory(c -> c.getValue().typeProperty());
        typeColumn.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Record.Type item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText("");
                else setText(item == Record.Type.INCOME ? "Доход" : "Расход");
            }
        });

        // Категория
        categoryColumn.setCellValueFactory(c -> c.getValue().categoryProperty());
        categoryColumn.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Category item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getDisplayName());
            }
        });

        // Сумма
        amountColumn.setCellValueFactory(c -> c.getValue().amountProperty());
        amountColumn.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : MONEY.format(item));
            }
        });

        // Примечание
        noteColumn.setCellValueFactory(c -> c.getValue().noteProperty());
    }

    // ===================== ИНФОРМАЦИЯ В САЙДБАРЕ =====================

    /** Пересчитать итоги по текущему (отфильтрованному) списку. */
    public void refreshInfo() {
        if (sidebar == null) return;
        sidebar.refreshInfoForRecords(filtered);
    }

    private String describeFilter() {
        TypeFilter tf = typeFilter.getValue();
        LocalDate from = dateFromPicker.getValue();
        LocalDate to = dateToPicker.getValue();

        StringBuilder sb = new StringBuilder("Список");
        if (tf == TypeFilter.INCOME) sb.append(": доходы");
        else if (tf == TypeFilter.EXPENSE) sb.append(": расходы");

        if (from != null && to != null) {
            sb.append(", ").append(from.format(DATE_FMT)).append("–").append(to.format(DATE_FMT));
        } else if (from != null) {
            sb.append(", с ").append(from.format(DATE_FMT));
        } else if (to != null) {
            sb.append(", по ").append(to.format(DATE_FMT));
        }

        sb.append(" (").append(filtered.size()).append(")");
        return sb.toString();
    }

    // ===================== ФИЛЬТРЫ =====================

    @FXML
    private void onApplyFilters() {
        filtered.setPredicate(buildPredicate());
        refreshInfo();
    }

    @FXML
    private void onResetFilters() {
        typeFilter.getSelectionModel().select(TypeFilter.ALL);
        dateFromPicker.setValue(null);
        dateToPicker.setValue(null);
        amountFromField.clear();
        amountToField.clear();
        filtered.setPredicate(r -> true);
        refreshInfo();
    }

    private Predicate<Record> buildPredicate() {
        Predicate<Record> p = r -> true;

        TypeFilter tf = typeFilter.getValue();
        if (tf == TypeFilter.INCOME) {
            p = p.and(r -> r.getType() == Record.Type.INCOME);
        } else if (tf == TypeFilter.EXPENSE) {
            p = p.and(r -> r.getType() == Record.Type.EXPENSE);
        }

        LocalDate from = dateFromPicker.getValue();
        if (from != null) p = p.and(r -> !r.getDate().isBefore(from));

        LocalDate to = dateToPicker.getValue();
        if (to != null) p = p.and(r -> !r.getDate().isAfter(to));

        BigDecimal amountFrom = parseAmount(amountFromField.getText());
        if (amountFrom != null) p = p.and(r -> r.getAmount().compareTo(amountFrom) >= 0);

        BigDecimal amountTo = parseAmount(amountToField.getText());
        if (amountTo != null) p = p.and(r -> r.getAmount().compareTo(amountTo) <= 0);

        return p;
    }

    private BigDecimal parseAmount(String text) {
        if (text == null || text.isBlank()) return null;
        try {
            String cleaned = text.trim().replace(" ", "").replace(',', '.');
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return null;   // невалидное поле — не участвует в фильтре
        }
    }

    public void refreshTable() {
        if (recordTable != null) recordTable.refresh();
    }

    // ===================== КАРТОЧКА =====================

    private void openRecordCard(Record record) {
        RecordCardOpener.open(record, context, () -> {
            // после сохранения/удаления — пересчитать итоги по filtered
            refreshInfo();
            // TableView сам обновится: либо ObservableList (add/remove),
            // либо property-биндинги (update).
        });
    }
}