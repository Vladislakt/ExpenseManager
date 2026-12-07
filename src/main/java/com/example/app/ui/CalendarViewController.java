package com.example.app.ui;

import com.example.app.AppContext;
import com.example.app.model.Record;
import com.example.app.service.RecordService;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CalendarViewController {

    @FXML private Label yearLabel;
    @FXML private Label monthLabel;
    @FXML private TextField dateSearchField;
    @FXML private GridPane calendarGrid;
    @FXML private VBox selectedDayPanel;
    @FXML private Label selectedDayLabel;

    @FXML private DatePicker periodFromPicker;
    @FXML private DatePicker periodToPicker;

    private AppContext context;
    private WorkSidebarController sidebar;
    private RecordService service;

    private static final DateTimeFormatter MONTH_FMT =
            DateTimeFormatter.ofPattern("LLLL yyyy", Locale.forLanguageTag("ru"));
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale.forLanguageTag("ru"));
    private static final DateTimeFormatter INPUT_FMT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final NumberFormat MONEY =
            NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU"));

    static {
        MONEY.setMinimumFractionDigits(2);
        MONEY.setMaximumFractionDigits(2);
    }

    public void init(AppContext context, WorkSidebarController sidebar) {
        this.context = context;
        this.sidebar = sidebar;
        this.service = context.getRecordService();

        context.displayedMonthProperty().addListener((obs, o, n) -> renderMonth());
        context.selectedDateProperty().addListener((obs, o, n) -> {
            rebuildGridOnly();
            if (n != null) showDayRecords(n);
            else hideDayPanel();
        });

        periodFromPicker.setValue(context.getPeriodFrom());
        periodToPicker.setValue(context.getPeriodTo());

        context.setSelectedDate(LocalDate.now());
        context.setDisplayedMonth(YearMonth.from(LocalDate.now()));
        renderMonth();
    }

    public void refreshInfo() {
        if (sidebar == null) return;

        if (context.isPeriodActive()) {
            LocalDate from = context.getEffectivePeriodFrom();
            LocalDate to   = context.getEffectivePeriodTo();
            sidebar.refreshInfoForPeriod(from, to);
        } else {
            sidebar.refreshInfoForMonth(context.getDisplayedMonth());
        }

        rebuildGridOnly();
        LocalDate selected = context.getSelectedDate();
        if (selected != null && selectedDayPanel.isVisible()) {
            showDayRecords(selected);
        }
    }

    // ===================== ГЛАВНОЕ: renderMonth =====================

    private void renderMonth() {
        YearMonth month = context.getDisplayedMonth();
        yearLabel.setText(String.valueOf(month.getYear()));
        monthLabel.setText(capitalize(month.format(MONTH_FMT)));

        // 1. Удалить все ячейки дней (строки >= 1), заголовки (строка 0) остаются
        calendarGrid.getChildren().removeIf(node -> {
            Integer row = GridPane.getRowIndex(node);
            return row == null || row > 0;
        });

        List<LocalDate> days = buildGridDynamic(month);
        int weeks = days.size() / 7;

        calendarGrid.getRowConstraints().clear();
        calendarGrid.getRowConstraints().add(new RowConstraints(24));   // заголовки Пн–Вс
        for (int i = 0; i < weeks; i++) {
            RowConstraints rc = new RowConstraints();
            rc.setVgrow(Priority.ALWAYS);
            rc.setMinHeight(56);
            rc.setPrefHeight(70);
            calendarGrid.getRowConstraints().add(rc);
        }

        // 4. Добавить ячейки
        LocalDate today = LocalDate.now();
        LocalDate selected = context.getSelectedDate();
        for (int i = 0; i < days.size(); i++) {
            LocalDate date = days.get(i);
            VBox cell = buildDayCell(date, month, today, selected);
            calendarGrid.add(cell, i % 7, 1 + i / 7);
        }

        // 5. Панель дня + итоги
        if (selected != null) showDayRecords(selected);
        else                  hideDayPanel();
        refreshInfo();
    }

    // ===================== buildGridDynamic =====================

    private List<LocalDate> buildGridDynamic(YearMonth month) {
        LocalDate first = month.atDay(1);
        LocalDate last  = month.atEndOfMonth();

        int shiftStart = first.getDayOfWeek().getValue() - 1;   // Пн=1..Вс=7 → 0..6
        LocalDate start = first.minusDays(shiftStart);

        int shiftEnd = 7 - last.getDayOfWeek().getValue();      // Вс=7 → 0, Пн=1 → 6
        LocalDate end = last.plusDays(shiftEnd);

        List<LocalDate> days = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            days.add(d);
        }

        if (days.size() % 7 != 0) {
            throw new IllegalStateException("Grid not multiple of 7: " + days.size());
        }
        return days;
    }

    // ===================== ЯЧЕЙКА ДНЯ =====================

    private VBox buildDayCell(LocalDate date, YearMonth month, LocalDate today, LocalDate selected) {
        VBox cell = new VBox(1);                    // ★ spacing 1 вместо 2
        cell.getStyleClass().add("day-cell");
        cell.setAlignment(Pos.TOP_LEFT);
        cell.setMaxWidth(Double.MAX_VALUE);
        cell.setMaxHeight(Double.MAX_VALUE);
        cell.setMinHeight(56);                      // ★
        cell.setPrefHeight(70);                     // ★
        GridPane.setHgrow(cell, Priority.ALWAYS);
        GridPane.setVgrow(cell, Priority.ALWAYS);

        if (!YearMonth.from(date).equals(month)) cell.getStyleClass().add("day-outside");
        if (date.equals(today))                   cell.getStyleClass().add("day-today");
        if (date.equals(selected))                cell.getStyleClass().add("day-selected");

        if (context.isPeriodActive()) {
            LocalDate pFrom = context.getEffectivePeriodFrom();
            LocalDate pTo   = context.getEffectivePeriodTo();
            if (!date.isBefore(pFrom) && !date.isAfter(pTo)) {
                cell.getStyleClass().add("day-in-period");
            }
            if (date.equals(pFrom)) cell.getStyleClass().add("day-period-from");
            if (date.equals(pTo))   cell.getStyleClass().add("day-period-to");
        }

        Label dayNumber = new Label(String.valueOf(date.getDayOfMonth()));
        dayNumber.getStyleClass().add("day-number");

        boolean showTotals = context.getSettingsService()
                .getBoolean("calendar.showTotals", true); //параметр из настроек

        if (showTotals) {
            VBox totals = new VBox(0);                  // ★ spacing 0
            totals.setAlignment(Pos.CENTER);
            totals.setMaxWidth(Double.MAX_VALUE);

            BigDecimal income = BigDecimal.ZERO;
            BigDecimal expense = BigDecimal.ZERO;
            for (Record r : service.findByDate(date)) {
                if (r.getType() == Record.Type.INCOME) income = income.add(r.getAmount());
                else                                   expense = expense.add(r.getAmount());
            }
            if (income.signum() > 0) {
                Label l = new Label("+" + MONEY.format(income));
                l.getStyleClass().add("day-income");
                totals.getChildren().add(l);
            }
            if (expense.signum() > 0) {
                Label l = new Label("−" + MONEY.format(expense));
                l.getStyleClass().add("day-expense");
                totals.getChildren().add(l);
            }
            VBox.setVgrow(totals, Priority.ALWAYS);

            cell.getChildren().addAll(dayNumber, totals);
        } else {
            cell.getChildren().add(dayNumber);
        }
        cell.setOnMouseClicked(e -> onDayClicked(date));
        return cell;
    }

    private void onDayClicked(LocalDate date) {
        context.setSelectedDate(date);
    }

    private void rebuildGridOnly() {
        YearMonth month = context.getDisplayedMonth();
        calendarGrid.getChildren().removeIf(node -> {
            Integer row = GridPane.getRowIndex(node);
            return row == null || row > 0;
        });

        List<LocalDate> days = buildGridDynamic(month);
        LocalDate today = LocalDate.now();
        LocalDate selected = context.getSelectedDate();
        for (int i = 0; i < days.size(); i++) {
            calendarGrid.add(buildDayCell(days.get(i), month, today, selected),
                    i % 7, 1 + i / 7);
        }
    }

    // ===================== ПАНЕЛЬ ДНЯ =====================

    private void showDayRecords(LocalDate date) {
        selectedDayPanel.setVisible(true);
        selectedDayPanel.setManaged(true);
        selectedDayLabel.setText(capitalize(date.format(DATE_FMT)));

        List<Record> records = service.findByDate(date);
        List<Record> incomes  = records.stream().filter(r -> r.getType() == Record.Type.INCOME).toList();
        List<Record> expenses = records.stream().filter(r -> r.getType() == Record.Type.EXPENSE).toList();

        VBox incomeCol  = buildColumnWithHeader("Доходы",  incomes,  "income");
        VBox expenseCol = buildColumnWithHeader("Расходы", expenses, "expense");

        HBox columns = new HBox(16, incomeCol, expenseCol);
        HBox.setHgrow(incomeCol,  Priority.ALWAYS);
        HBox.setHgrow(expenseCol, Priority.ALWAYS);

        selectedDayPanel.getChildren().setAll(selectedDayLabel, columns);
    }

    private VBox buildColumnWithHeader(String title, List<Record> records, String kind) {
        BigDecimal total = records.stream()
                .map(Record::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Label header = new Label(title + " — " + MONEY.format(total));
        header.getStyleClass().add("section-title");

        VBox list = new VBox(6);
        list.getStyleClass().add("day-column");
        if (records.isEmpty()) {
            Label empty = new Label("—");
            empty.getStyleClass().add("placeholder");
            list.getChildren().add(empty);
        } else {
            for (Record r : records) {
                Label item = new Label(
                        MONEY.format(r.getAmount())
                                + "  •  " + r.getCategory().getDisplayName()
                                + (r.getNote() == null || r.getNote().isBlank() ? "" : "  —  " + r.getNote()));
                item.getStyleClass().addAll("record-item", kind);
                item.setMaxWidth(Double.MAX_VALUE);
                item.setOnMouseClicked(e -> openRecordCard(r));
                list.getChildren().add(item);
            }
        }

        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(160);
        scroll.setMinHeight(160);
        scroll.setMaxHeight(160);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.getStyleClass().add("day-scroll");

        VBox column = new VBox(6, header, scroll);
        column.getStyleClass().add("day-column-wrapper");
        HBox.setHgrow(column, Priority.ALWAYS);
        return column;
    }

    private void hideDayPanel() {
        selectedDayPanel.setVisible(false);
        selectedDayPanel.setManaged(false);
    }

    // ===================== НАВИГАЦИЯ =====================

    @FXML
    private void onPrevMonth() {
        context.setDisplayedMonth(context.getDisplayedMonth().minusMonths(1));
    }

    @FXML
    private void onNextMonth() {
        context.setDisplayedMonth(context.getDisplayedMonth().plusMonths(1));
    }

    @FXML
    private void onSearchDate() {
        String text = dateSearchField.getText();
        if (text == null || text.isBlank()) return;
        try {
            LocalDate date = LocalDate.parse(text.trim(), INPUT_FMT);
            context.setSelectedDate(date);
            context.setDisplayedMonth(YearMonth.from(date));
        } catch (DateTimeParseException e) {
            UiDialogs.warning(context,
                    "Неверный формат даты. Используйте дд.мм.гггг, например 01.12.2026");
        }
    }

    private void openRecordCard(Record record) {
        RecordCardOpener.open(record, context, () -> {
            LocalDate selected = context.getSelectedDate();
            if (selected != null) showDayRecords(selected);
            rebuildGridOnly();
            refreshInfo();
        });
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    @FXML
    private void onToday() {
        LocalDate today = LocalDate.now();
        context.setDisplayedMonth(YearMonth.from(today));
        context.setSelectedDate(today);
    }

    @FXML
    private void onApplyPeriod() {
        LocalDate from = periodFromPicker.getValue();
        LocalDate to   = periodToPicker.getValue();

        if (from == null && to == null) {
            UiDialogs.warning(context, "Укажите хотя бы одну дату периода");
            return;
        }

        if (from != null && to != null && from.isAfter(to)) {
            LocalDate tmp = from; from = to; to = tmp;
            periodFromPicker.setValue(from);
            periodToPicker.setValue(to);
        }

        context.setPeriodFrom(from);
        context.setPeriodTo(to);

        LocalDate lower = context.getEffectivePeriodFrom();
        context.setDisplayedMonth(YearMonth.from(lower));
        context.setSelectedDate(lower);

        rebuildGridOnly();
        refreshInfo();
    }

    @FXML
    private void onResetPeriod() {
        context.clearPeriod();
        periodFromPicker.setValue(null);
        periodToPicker.setValue(null);
        rebuildGridOnly();
        refreshInfo();
    }
}