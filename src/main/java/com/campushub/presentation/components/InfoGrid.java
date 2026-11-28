package com.campushub.presentation.components;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Two-column grid of "label / value" pairs used on every details screen. */
public class InfoGrid extends GridPane {

    private int count;

    public InfoGrid() {
        setHgap(28);
        setVgap(16);
        setPadding(new Insets(2, 0, 2, 0));
        for (int i = 0; i < 2; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(50);
            cc.setHgrow(Priority.ALWAYS);
            getColumnConstraints().add(cc);
        }
    }

    public InfoGrid add(String label, String value) {
        Label v = new Label(value == null || value.isBlank() ? "–" : value);
        v.setWrapText(true);
        v.getStyleClass().add("emphasis");
        return add(label, v);
    }

    public InfoGrid add(String label, Node value) {
        Label l = new Label(label);
        l.getStyleClass().addAll("muted", "small");
        VBox cell = new VBox(3, l, value);
        add(cell, count % 2, count / 2);
        count++;
        return this;
    }
}
