package com.campushub.presentation.components;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Friendly placeholder shown when a list or table has nothing to display. */
public class EmptyState extends VBox {

    public EmptyState(String icon, String title, String message) {
        getStyleClass().add("empty-state");
        StackPane bubble = new StackPane(new Icon(icon, 26).tint("tint-primary"));
        bubble.getStyleClass().addAll("icon-bubble", "tone-primary");
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("empty-state-title");
        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().add("muted");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(380);
        messageLabel.setStyle("-fx-text-alignment: center;");
        getChildren().addAll(bubble, titleLabel, messageLabel);
    }

    public EmptyState withAction(Node action) {
        getChildren().add(action);
        return this;
    }
}
