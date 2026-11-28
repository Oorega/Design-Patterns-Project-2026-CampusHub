package com.campushub.presentation.components;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Title + subtitle on the left, action buttons on the right. Shown at the top of every screen. */
public class PageHeader extends HBox {

    private final VBox texts = new VBox(4);
    private final HBox actions = new HBox(10);

    public PageHeader(String title, String subtitle, Node... actionNodes) {
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(16);
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("page-title");
        texts.getChildren().add(titleLabel);
        if (subtitle != null && !subtitle.isBlank()) {
            Label sub = new Label(subtitle);
            sub.getStyleClass().add("page-subtitle");
            sub.setWrapText(true);
            texts.getChildren().add(sub);
        }
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.getChildren().addAll(actionNodes);
        getChildren().addAll(texts, spacer, actions);
    }

    /** Adds a badge or other node directly beside the title. */
    public PageHeader withTitleNode(Node node) {
        Node title = texts.getChildren().get(0);
        HBox row = new HBox(12, title, node);
        row.setAlignment(Pos.CENTER_LEFT);
        texts.getChildren().set(0, row);
        return this;
    }
}
