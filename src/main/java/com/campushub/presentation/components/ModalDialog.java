package com.campushub.presentation.components;

import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.util.Theme;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.function.BooleanSupplier;

/** Themed modal dialogs: confirmation dialogs and form dialogs. All dialogs share this one implementation. */
public final class ModalDialog {

    private ModalDialog() {
    }

    /** Asks the user to confirm an action. Returns true if confirmed. */
    public static boolean confirm(AppContext ctx, String title, String message, String confirmText, boolean destructive) {
        Label text = new Label(message);
        text.setWrapText(true);
        text.setMaxWidth(400);
        return show(ctx, title, text, confirmText, destructive, () -> true);
    }

    /**
     * Shows {@code content} in a dialog. The {@code validator} runs when the user presses the confirm button; the
     * dialog only closes (and returns true) when it returns true, so it can show inline errors and stay open.
     */
    public static boolean form(AppContext ctx, String title, Node content, String confirmText, BooleanSupplier validator) {
        return show(ctx, title, content, confirmText, false, validator);
    }

    private static boolean show(AppContext ctx, String title, Node content, String confirmText, boolean destructive,
                                BooleanSupplier validator) {
        Stage dialog = new Stage(StageStyle.TRANSPARENT);
        dialog.initModality(Modality.APPLICATION_MODAL);
        if (ctx.stage() != null) {
            dialog.initOwner(ctx.stage());
        }
        boolean[] confirmed = {false};

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("dialog-title");

        Button cancel = Buttons.secondary("Cancel", null, dialog::close);
        cancel.setCancelButton(true);
        Button ok = destructive ? Buttons.danger(confirmText, null, null) : Buttons.primary(confirmText, null, null);
        ok.setDefaultButton(true);
        ok.setOnAction(e -> {
            if (validator.getAsBoolean()) {
                confirmed[0] = true;
                dialog.close();
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox buttons = new HBox(10, spacer, cancel, ok);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(16, titleLabel, content, buttons);
        root.getStyleClass().add("dialog-root");
        root.setMinWidth(440);
        StackPane shell = new StackPane(root);
        shell.getStyleClass().add("dialog-shell");

        Scene scene = new Scene(shell);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(Theme.stylesheet());
        dialog.setScene(scene);
        dialog.setOnShown(e -> {
            Stage owner = ctx.stage();
            if (owner != null) {
                dialog.setX(owner.getX() + (owner.getWidth() - dialog.getWidth()) / 2);
                dialog.setY(owner.getY() + (owner.getHeight() - dialog.getHeight()) / 2);
            }
        });
        dialog.showAndWait();
        return confirmed[0];
    }
}
