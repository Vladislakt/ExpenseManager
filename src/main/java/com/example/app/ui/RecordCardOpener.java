package com.example.app.ui;

import com.example.app.AppContext;
import com.example.app.model.Record;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Dialog;

import java.io.IOException;

public final class RecordCardOpener {

    private RecordCardOpener() {}

    public static void open(Record record, AppContext context, Runnable onChanged) {
        Dialog<Record> dialog = new Dialog<>();
        dialog.setTitle("Карточка записи");

        FXMLLoader loader = new FXMLLoader(RecordCardOpener.class.getResource(
                "/com/example/app/ui/record-card-dialog.fxml"));
        loader.setControllerFactory(context::createController);
        try {
            dialog.getDialogPane().setContent(loader.load());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }

        RecordCardController c = loader.getController();
        c.init(record, context, dialog);
        dialog.showAndWait();

        if ((c.isDeleted() || dialog.getResult() != null) && onChanged != null) {
            onChanged.run();
        }
    }
}