package com.campushub.presentation.components;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** Overlay (bottom-right) that shows short feedback messages after an action. */
public class ToastHost extends VBox {

    public ToastHost() {
        setAlignment(Pos.BOTTOM_RIGHT);
        setSpacing(10);
        setPadding(new Insets(0, 24, 24, 24));
        setPickOnBounds(false);
    }

    public void show(String message, BadgeKind kind) {
        String icon = switch (kind) {
            case SUCCESS -> "check-circle";
            case DANGER -> "x-circle";
            case WARNING -> "alert";
            default -> "info";
        };
        Label text = new Label(message);
        text.setWrapText(true);
        text.setMaxWidth(340);
        HBox toast = new HBox(10, new Icon(icon, 18), text);
        toast.getStyleClass().addAll("toast", "toast-" + kind.css());
        toast.setMaxWidth(HBox.USE_PREF_SIZE);
        getChildren().add(toast);

        PauseTransition wait = new PauseTransition(Duration.seconds(3.2));
        wait.setOnFinished(e -> {
            FadeTransition fade = new FadeTransition(Duration.millis(300), toast);
            fade.setToValue(0);
            fade.setOnFinished(done -> getChildren().remove(toast));
            fade.play();
        });
        wait.play();
    }
}
