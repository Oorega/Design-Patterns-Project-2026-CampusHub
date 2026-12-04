package com.campushub.presentation.components;

import com.campushub.presentation.viewmodel.ActivityItem;
import com.campushub.presentation.util.Formats;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** One line of the recent-activity feed. */
public class ActivityRow extends HBox {

    public ActivityRow(ActivityItem a) {
        setSpacing(12);
        setAlignment(Pos.CENTER_LEFT);
        StackPane bubble = new StackPane(new Icon(a.icon(), 16));
        bubble.getStyleClass().addAll("icon-bubble", "tone-" + a.tone().css());
        bubble.setMinSize(34, 34);
        bubble.setPrefSize(34, 34);
        bubble.setMaxSize(34, 34);
        Label text = new Label(a.text());
        text.setWrapText(true);
        Label time = new Label(Formats.ago(a.time()));
        time.getStyleClass().addAll("muted", "small");
        VBox texts = new VBox(1, text, time);
        HBox.setHgrow(texts, Priority.ALWAYS);
        getChildren().addAll(bubble, texts);
    }
}
