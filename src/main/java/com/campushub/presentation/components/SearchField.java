package com.campushub.presentation.components;

import javafx.beans.property.StringProperty;
import javafx.geometry.Pos;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/** Text field with a leading search icon. */
public class SearchField extends HBox {

    private final TextField field = new TextField();

    public SearchField(String prompt) {
        getStyleClass().add("search-field");
        setAlignment(Pos.CENTER_LEFT);
        field.setPromptText(prompt);
        HBox.setHgrow(field, Priority.ALWAYS);
        getChildren().addAll(new Icon("search", 16).tint("tint-muted"), field);
        field.focusedProperty().addListener((obs, was, focused) -> {
            if (focused) {
                getStyleClass().add("search-field-focused");
            } else {
                getStyleClass().remove("search-field-focused");
            }
        });
    }

    public StringProperty textProperty() {
        return field.textProperty();
    }

    public String getText() {
        return field.getText();
    }

    public void clear() {
        field.clear();
    }
}
