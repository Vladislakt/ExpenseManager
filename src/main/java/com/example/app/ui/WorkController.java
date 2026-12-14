package com.example.app.ui;

import com.example.app.AppContext;
import com.example.app.model.Record;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Dialog;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.time.LocalDate;

public class WorkController {

    public enum DisplayType { CALENDAR, LIST }

    @FXML private StackPane contentArea;
    @FXML private Node sidebar;
    @FXML private WorkSidebarController sidebarController;

    private final AppContext context;
    private DisplayType currentDisplay = DisplayType.CALENDAR;
    private Object currentViewController;

    public WorkController(AppContext context) { this.context = context; }

    @FXML
    public void initialize() {
        context.setCurrentWorkController(this);
        sidebarController.init(context);
        sidebarController.setWorkController(this);

        // Единственная подписка на изменения записей — обновляем только активный вид.
        context.getRecordService().getAll().addListener(
                (ListChangeListener<Record>) c -> refreshCurrentViewInfo());

        showCalendarView();
    }

    public void openChooseDisplayDialog() {
        Dialog<DisplayType> dialog = new Dialog<>();
        dialog.setTitle("Выбор отображения");

        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/com/example/app/ui/display-chooser-dialog.fxml"));
        loader.setControllerFactory(context::createController);
        try {
            dialog.getDialogPane().setContent(loader.load());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }

        dialog.getDialogPane().getStylesheets().setAll(
                context.getThemeService().currentStylesheets());

        DisplayChooserController c = loader.getController();
        c.init(dialog, currentDisplay);   // ★ currentDisplay — текущий вид

        dialog.showAndWait().ifPresent(this::switchDisplay);
    }

    public void switchDisplay(DisplayType type) {
        if (type == currentDisplay) return;
        currentDisplay = type;
        if (type == DisplayType.CALENDAR) showCalendarView();
        else                              showListView();
    }

    public void refreshCurrentViewInfo() {
        if (currentViewController instanceof CalendarViewController cv) cv.refreshInfo();
        else if (currentViewController instanceof ListViewController lv) lv.refreshInfo();
    }

    private void showCalendarView() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/com/example/app/ui/work-calendar-view.fxml"));
        loader.setControllerFactory(context::createController);
        Parent view;
        try { view = loader.load(); }
        catch (IOException e) { throw new IllegalStateException(e); }

        CalendarViewController c = loader.getController();
        c.init(context, sidebarController);
        currentViewController = c;
        contentArea.getChildren().setAll(view);
        c.refreshInfo();
    }

    private void showListView() {
        context.setSelectedDate(LocalDate.now());
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/com/example/app/ui/work-list-view.fxml"));
        loader.setControllerFactory(context::createController);
        Parent view;
        try { view = loader.load(); }
        catch (IOException e) { throw new IllegalStateException(e); }

        ListViewController c = loader.getController();
        c.init(context, sidebarController);
        currentViewController = c;
        contentArea.getChildren().setAll(view);
        c.refreshInfo();
    }
}