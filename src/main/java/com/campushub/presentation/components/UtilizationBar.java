package com.campushub.presentation.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Labelled progress bar showing a percentage. */
public class UtilizationBar extends VBox {

    public UtilizationBar(String label, int percent, String colorClass) {
        super(6);
        Label name = new Label(label);
        name.getStyleClass().add("emphasis");
        Label value = new Label(percent + "%");
        value.getStyleClass().addAll("muted", "small");
        HBox top = new HBox(name, Layouts.spacer(), value);
        top.setAlignment(Pos.CENTER_LEFT);
        ProgressBar bar = new ProgressBar(percent / 100.0);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setPrefHeight(10);
        if (colorClass != null) {
            bar.getStyleClass().add(colorClass);
        }
        HBox.setHgrow(bar, Priority.ALWAYS);
        getChildren().addAll(top, bar);
    }
}
