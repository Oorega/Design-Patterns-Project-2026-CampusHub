package com.campushub.presentation.components;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/** Inline notice (info / warning / danger / success). */
public class Banner extends HBox {

    public Banner(String message, BadgeKind kind, String icon) {
        getStyleClass().addAll("banner", "banner-" + kind.css());
        Label text = new Label(message);
        text.setWrapText(true);
        HBox.setHgrow(text, Priority.ALWAYS);
        getChildren().addAll(new Icon(icon, 18), text);
    }
}
