package com.example.app.ui;

import com.example.app.AppContext;
import com.example.app.service.FontService;
import com.example.app.service.FormatService;
import com.example.app.service.ThemeService;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;

public class SettingsController {

    @FXML private ComboBox<ThemeService.Theme> themeCombo;
    @FXML private ComboBox<FontService.Size> fontSizeCombo;
    @FXML private ComboBox<FormatService.DateFormat> dateFormatCombo;
    @FXML private CheckBox showTotalsCheck;

    private final AppContext context;

    public SettingsController(AppContext context) {
        this.context = context;
    }

    @FXML
    public void initialize() {
        ThemeService themeService = context.getThemeService();

        themeCombo.getItems().setAll(ThemeService.Theme.values());
        themeCombo.setValue(themeService.getCurrent());

        themeCombo.valueProperty().addListener((obs, oldT, newT) -> {
            if (newT != null) themeService.setTheme(newT);
        });

        fontSizeCombo.getItems().setAll(FontService.Size.values());
        fontSizeCombo.setValue(context.getFontService().getCurrent());
        fontSizeCombo.valueProperty().addListener((obs, o, n) -> {
            if (n != null) context.getFontService().setSize(n);
        });

        dateFormatCombo.getItems().setAll(FormatService.DateFormat.values());
        dateFormatCombo.setValue(context.getFormatService().getDateFormat());
        dateFormatCombo.valueProperty().addListener((obs, o, n) -> {
            if (n != null) {
                context.getFormatService().setDateFormat(n);
                context.getNavigationService().refreshCurrentView();  // перерисовать
            }
        });

        showTotalsCheck.setSelected(
                context.getSettingsService().getBoolean("calendar.showTotals", true));
        showTotalsCheck.selectedProperty().addListener((obs, o, n) -> {
            context.getSettingsService().setBoolean("calendar.showTotals", n);
            context.getNavigationService().refreshCurrentView();
        });
    }

    @FXML
    private void onBack() {
        context.getNavigationService().showMain();
    }
}