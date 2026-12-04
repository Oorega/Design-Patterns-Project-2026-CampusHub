package com.campushub.presentation.components;

import com.campushub.presentation.viewmodel.ReservationItem;
import com.campushub.presentation.util.Formats;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Compact row for a reservation: date block, title, time, status badge and optional action buttons. */
public class ReservationCard extends HBox {

    public ReservationCard(ReservationItem r, Runnable onOpen, Node... actions) {
        getStyleClass().add("row-item");
        setSpacing(14);
        setAlignment(Pos.CENTER_LEFT);

        Label day = new Label(String.valueOf(r.date().getDayOfMonth()));
        day.getStyleClass().add("date-block-day");
        Label month = new Label(Formats.SHORT_DATE.format(r.date()).replaceAll("\\d+ ", "").toUpperCase());
        month.getStyleClass().add("date-block-month");
        VBox dateBlock = new VBox(0, day, month);
        dateBlock.getStyleClass().add("date-block");

        Label title = new Label(r.resourceName());
        title.getStyleClass().add("emphasis");
        Label sub = new Label(r.timeRange() + " · " + r.purpose());
        sub.getStyleClass().addAll("muted", "small");
        VBox texts = new VBox(2, title, sub);
        HBox.setHgrow(texts, Priority.ALWAYS);

        getChildren().addAll(dateBlock, texts, StatusBadge.of(r.status()));
        getChildren().addAll(actions);
        if (onOpen != null) {
            setCursor(Cursor.HAND);
            setOnMouseClicked(e -> {
                if (e.getTarget() instanceof Node n && isInsideButton(n)) {
                    return;
                }
                onOpen.run();
            });
        }
    }

    private static boolean isInsideButton(Node node) {
        for (Node n = node; n != null; n = n.getParent()) {
            if (n instanceof javafx.scene.control.ButtonBase) {
                return true;
            }
        }
        return false;
    }
}
