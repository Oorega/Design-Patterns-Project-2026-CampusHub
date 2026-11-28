package com.campushub.presentation.components;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** White surface container with the standard radius, border and shadow. */
public class Card extends VBox {

    public Card() {
        getStyleClass().add("card");
        setSpacing(14);
    }

    public Card(String title) {
        this();
        getChildren().add(titleLabel(title));
    }

    /** Card whose heading row also holds a trailing control (button, badge, link ...). */
    public Card(String title, Node trailing) {
        this();
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(8, titleLabel(title), spacer, trailing);
        header.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(header);
    }

    public Card with(Node... nodes) {
        getChildren().addAll(nodes);
        return this;
    }

    private static Label titleLabel(String title) {
        Label label = new Label(title);
        label.getStyleClass().add("card-title");
        return label;
    }
}
