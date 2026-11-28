package com.campushub.presentation.components;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;

/** Single-choice pill filter (e.g. Upcoming / Past / Cancelled). Always has exactly one selected value. */
public class ChipGroup<T> extends FlowPane {

    private final ToggleGroup group = new ToggleGroup();
    private final ObjectProperty<T> value = new SimpleObjectProperty<>();

    public ChipGroup() {
        setHgap(8);
        setVgap(8);
        group.selectedToggleProperty().addListener((obs, old, selected) -> {
            if (selected == null) {
                // never allow "nothing selected"
                if (old != null) {
                    old.setSelected(true);
                }
                return;
            }
            @SuppressWarnings("unchecked")
            T data = (T) selected.getUserData();
            value.set(data);
        });
    }

    public ChipGroup<T> add(String label, T data) {
        ToggleButton chip = new ToggleButton(label);
        chip.getStyleClass().add("chip");
        chip.setUserData(data);
        chip.setToggleGroup(group);
        getChildren().add(chip);
        if (group.getSelectedToggle() == null) {
            chip.setSelected(true);
        }
        return this;
    }

    public ObjectProperty<T> valueProperty() {
        return value;
    }

    public T getValue() {
        return value.get();
    }

    public void select(T data) {
        for (Toggle toggle : group.getToggles()) {
            if (data == null ? toggle.getUserData() == null : data.equals(toggle.getUserData())) {
                toggle.setSelected(true);
                return;
            }
        }
    }
}
