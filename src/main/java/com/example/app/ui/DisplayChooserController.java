package com.example.app.ui;

import com.example.app.ui.WorkController.DisplayType;
import javafx.fxml.FXML;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;

public class DisplayChooserController {

    private Dialog<DisplayType> dialog;

    public void init(Dialog<DisplayType> dialog, DisplayType current) {
        this.dialog = dialog;

        String calendarText = (current == DisplayType.CALENDAR) ? "Календарь ✓" : "Календарь";
        String listText     = (current == DisplayType.LIST)     ? "Список ✓"     : "Список";

        // ★ OTHER — чтобы ни одна не была default (не выделялась цветом)
        ButtonType calendarBtn = new ButtonType(calendarText, ButtonBar.ButtonData.OTHER);
        ButtonType listBtn     = new ButtonType(listText,     ButtonBar.ButtonData.OTHER);
        ButtonType cancelBtn   = new ButtonType("Отмена",     ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().setAll(calendarBtn, listBtn, cancelBtn);

        dialog.setResultConverter(bt -> {
            if (bt == calendarBtn) return DisplayType.CALENDAR;
            if (bt == listBtn)     return DisplayType.LIST;
            return null;
        });
    }
}