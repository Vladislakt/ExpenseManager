package com.example.app;

import com.example.app.repository.RecordRepository;
import com.example.app.repository.SqliteRecordRepository;
import com.example.app.service.*;
import com.example.app.ui.WorkController;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.io.File;
import java.time.LocalDate;
import java.time.YearMonth;

public class AppContext {

    private SettingsService settingsService;
    private ThemeService themeService;
    private RecordService recordService;
    private XmlBackupService xmlBackupService;
    private NavigationService navigationService;
    private FormatService formatService;
    private FontService fontService;
    private CategoryService categoryService;

    private WorkController currentWorkController;


    // Общее состояние UI рабочего экрана
    private final ObjectProperty<YearMonth> displayedMonth =
            new SimpleObjectProperty<>(YearMonth.now());
    private final ObjectProperty<LocalDate> selectedDate =
            new SimpleObjectProperty<>(null);
    private final ObjectProperty<LocalDate> periodFrom = new SimpleObjectProperty<>(null);
    private final ObjectProperty<LocalDate> periodTo = new SimpleObjectProperty<>(null);


    public void init() {
        settingsService = new SettingsService(new File("app.properties"));
        themeService = new ThemeService(settingsService);
        formatService = new FormatService(settingsService);
        fontService = new FontService(settingsService);
        categoryService = new CategoryService(settingsService);
        categoryService.loadCustom();

        RecordRepository repository = new SqliteRecordRepository("expenses.db", categoryService);
        repository.init();
        recordService = new RecordService(repository);
        recordService.load();

        xmlBackupService = new XmlBackupService(repository, recordService, categoryService);
        navigationService = new NavigationService(this);
    }

    public SettingsService getSettingsService() { return settingsService; }
    public ThemeService getThemeService() { return themeService; }
    public RecordService getRecordService() { return recordService; }
    public XmlBackupService getXmlBackupService() { return xmlBackupService; }
    public NavigationService getNavigationService() { return navigationService; }
    public FormatService getFormatService() { return formatService; }
    public FontService getFontService() { return fontService; }
    public CategoryService getCategoryService() { return categoryService; }

    public void setCurrentWorkController(WorkController c) { this.currentWorkController = c; }
    public WorkController getCurrentWorkController() { return currentWorkController; }

    public ObjectProperty<YearMonth> displayedMonthProperty() { return displayedMonth; }
    public YearMonth getDisplayedMonth() { return displayedMonth.get(); }
    public void setDisplayedMonth(YearMonth m) { displayedMonth.set(m); }

    public ObjectProperty<LocalDate> selectedDateProperty() { return selectedDate; }
    public LocalDate getSelectedDate() { return selectedDate.get(); }
    public void setSelectedDate(LocalDate d) { selectedDate.set(d); }

    public ObjectProperty<LocalDate> periodFromProperty() { return periodFrom; }
    public LocalDate getPeriodFrom() { return periodFrom.get(); }
    public void setPeriodFrom(LocalDate d) { periodFrom.set(d); }

    public ObjectProperty<LocalDate> periodToProperty() { return periodTo; }
    public LocalDate getPeriodTo() { return periodTo.get(); }
    public void setPeriodTo(LocalDate d) { periodTo.set(d); }

    public boolean isPeriodActive() {
        return periodFrom.get() != null || periodTo.get() != null;
    }

    public LocalDate getEffectivePeriodFrom() {
        LocalDate a = periodFrom.get();
        LocalDate b = periodTo.get();
        if (a == null && b == null) return null;
        LocalDate today = LocalDate.now();
        if (a == null) a = today;
        if (b == null) b = today;
        return a.isBefore(b) ? a : b;
    }

    public LocalDate getEffectivePeriodTo() {
        LocalDate a = periodFrom.get();
        LocalDate b = periodTo.get();
        if (a == null && b == null) return null;
        LocalDate today = LocalDate.now();
        if (a == null) a = today;
        if (b == null) b = today;
        return a.isAfter(b) ? a : b;
    }

    public void clearPeriod() {
        periodFrom.set(null);
        periodTo.set(null);
    }

    public Object createController(Class<?> c) {
        try {
            try {
                return c.getDeclaredConstructor(AppContext.class).newInstance(this);
            } catch (NoSuchMethodException ignored) {
                return c.getDeclaredConstructor().newInstance();
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Не удалось создать контроллер " + c, e);
        }
    }
}