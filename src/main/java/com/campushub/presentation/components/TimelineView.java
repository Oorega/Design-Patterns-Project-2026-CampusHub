package com.campushub.presentation.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/** Vertical step list used for reservation lifecycles and approval history. */
public class TimelineView extends VBox {

    public enum StepState { DONE, CURRENT, UPCOMING, FAILED }

    private record Step(String title, String detail, StepState state) {
    }

    private final List<Step> steps = new ArrayList<>();

    public TimelineView step(String title, String detail, StepState state) {
        steps.add(new Step(title, detail, state));
        rebuild();
        return this;
    }

    private void rebuild() {
        getChildren().clear();
        for (int i = 0; i < steps.size(); i++) {
            Step step = steps.get(i);
            boolean last = i == steps.size() - 1;

            Region dot = new Region();
            dot.getStyleClass().add("timeline-dot");
            switch (step.state()) {
                case DONE -> dot.getStyleClass().add("timeline-dot-done");
                case CURRENT -> dot.getStyleClass().add("timeline-dot-current");
                case FAILED -> dot.getStyleClass().add("timeline-dot-bad");
                default -> { }
            }
            VBox rail = new VBox(4, dot);
            rail.setAlignment(Pos.TOP_CENTER);
            rail.setMinWidth(16);
            if (!last) {
                Region line = new Region();
                line.getStyleClass().add("timeline-line");
                if (step.state() == StepState.DONE) {
                    line.getStyleClass().add("timeline-line-done");
                }
                VBox.setVgrow(line, Priority.ALWAYS);
                rail.getChildren().add(line);
            }

            Label title = new Label(step.title());
            title.getStyleClass().add("emphasis");
            title.setWrapText(true);
            VBox texts = new VBox(2, title);
            if (step.detail() != null && !step.detail().isBlank()) {
                Label detail = new Label(step.detail());
                detail.getStyleClass().addAll("muted", "small");
                detail.setWrapText(true);
                texts.getChildren().add(detail);
            }
            texts.setPadding(new javafx.geometry.Insets(0, 0, last ? 0 : 16, 0));

            HBox row = new HBox(12, rail, texts);
            HBox.setHgrow(texts, Priority.ALWAYS);
            getChildren().add(row);
        }
    }
}
