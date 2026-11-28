package com.campushub.presentation.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.Cursor;

/** Dashboard statistic: tinted icon, big number, label and an optional hint line. */
public class StatCard extends HBox {

    private final Label valueLabel = new Label();

    public StatCard(String icon, String label, String value, String hint, BadgeKind tone) {
        getStyleClass().add("card");
        setSpacing(14);
        setAlignment(Pos.CENTER_LEFT);

        StackPane bubble = new StackPane(new Icon(icon, 22));
        bubble.getStyleClass().addAll("icon-bubble", "tone-" + tone.css());

        Label name = new Label(label);
        name.getStyleClass().addAll("muted", "small");
        valueLabel.setText(value);
        valueLabel.getStyleClass().add("stat-value");
        VBox texts = new VBox(2, name, valueLabel);
        if (hint != null && !hint.isBlank()) {
            Label h = new Label(hint);
            h.getStyleClass().addAll("muted", "small");
            texts.getChildren().add(h);
        }
        getChildren().addAll(bubble, texts);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    /** Makes the whole card clickable (e.g. jump to the related screen). */
    public StatCard onClick(Runnable action) {
        setCursor(Cursor.HAND);
        getStyleClass().add("card-hover");
        setOnMouseClicked(e -> action.run());
        return this;
    }
}
