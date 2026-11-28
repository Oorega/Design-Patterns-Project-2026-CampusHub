package com.campushub.presentation.components;

import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

/** Round badge with the user's initials. */
public class Avatar extends StackPane {

    public Avatar(String initials, double size) {
        getStyleClass().add("avatar");
        if (size >= 56) {
            getStyleClass().add("avatar-lg");
        }
        setMinSize(size, size);
        setPrefSize(size, size);
        setMaxSize(size, size);
        Label text = new Label(initials);
        text.getStyleClass().add("avatar-text");
        getChildren().add(text);
    }
}
