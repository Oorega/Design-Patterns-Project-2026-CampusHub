package com.campushub.presentation.components;

import javafx.scene.Node;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Label + input + inline validation message. */
public class FormField extends VBox {

    private final Node input;
    private final Label errorLabel = new Label();

    public FormField(String label, Node input) {
        this(label, input, null);
    }

    public FormField(String label, Node input, String hint) {
        super(6);
        this.input = input;
        Label title = new Label(label);
        title.getStyleClass().add("field-label");
        if (input instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
        errorLabel.getStyleClass().add("field-error");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        getChildren().addAll(title, input);
        if (hint != null && !hint.isBlank()) {
            Label hintLabel = new Label(hint);
            hintLabel.getStyleClass().add("field-hint");
            hintLabel.setWrapText(true);
            getChildren().add(hintLabel);
        }
        getChildren().add(errorLabel);
    }

    public void setError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        if (!input.getStyleClass().contains("input-error")) {
            input.getStyleClass().add("input-error");
        }
    }

    public void clearError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        input.getStyleClass().remove("input-error");
    }

    /** Validates a condition: shows the message and returns false when it fails. */
    public boolean require(boolean valid, String message) {
        if (valid) {
            clearError();
        } else {
            setError(message);
        }
        return valid;
    }

    public Node input() {
        return input;
    }

    /** Convenience for controls that should fill the available width. */
    public static <T extends Control> T stretch(T control) {
        control.setMaxWidth(Double.MAX_VALUE);
        return control;
    }
}
