package com.campushub.presentation.components;

import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;

import java.util.List;

/** Wrapping row of small feature/equipment tags. */
public class FeatureTags extends FlowPane {

    public FeatureTags(List<String> features) {
        super(6, 6);
        for (String feature : features) {
            Label tag = new Label(feature);
            tag.getStyleClass().add("feature-tag");
            getChildren().add(tag);
        }
    }
}
