package com.campushub.presentation.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

/** Pill with a coloured dot and a label; used for every status in the application. */
public class StatusBadge extends HBox {

    public StatusBadge(String text, BadgeKind kind) {
        getStyleClass().addAll("badge", "badge-" + kind.css());
        Region dot = new Region();
        dot.getStyleClass().add("badge-dot");
        Label label = new Label(text);
        label.getStyleClass().add("badge-label");
        getChildren().addAll(dot, label);
        setAlignment(Pos.CENTER_LEFT);
        setMaxWidth(USE_PREF_SIZE);
        setMaxHeight(USE_PREF_SIZE);
    }

    public static StatusBadge of(Badged value) {
        return new StatusBadge(value.label(), value.kind());
    }
}
