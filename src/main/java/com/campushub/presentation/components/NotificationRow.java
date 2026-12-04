package com.campushub.presentation.components;

import com.campushub.presentation.viewmodel.NotificationItem;
import com.campushub.presentation.util.Formats;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** One notification: category icon, text, relative time, unread marker and mark-as-read action. */
public class NotificationRow extends HBox {

    public NotificationRow(NotificationItem n, Runnable onToggleRead) {
        getStyleClass().add("row-item");
        if (!n.read()) {
            getStyleClass().add("row-item-unread");
        }
        setSpacing(14);
        setAlignment(Pos.CENTER_LEFT);

        StackPane bubble = new StackPane(new Icon(n.category().icon(), 20));
        bubble.getStyleClass().addAll("icon-bubble", "tone-" + n.category().kind().css());

        Label title = new Label(n.title());
        title.getStyleClass().add("emphasis");
        Label message = new Label(n.message());
        message.setWrapText(true);
        message.getStyleClass().addAll("muted");
        Label meta = new Label(n.category().label() + " · " + Formats.ago(n.time()));
        meta.getStyleClass().addAll("muted", "small");
        VBox texts = new VBox(3, title, message, meta);
        HBox.setHgrow(texts, Priority.ALWAYS);

        Region dot = new Region();
        dot.getStyleClass().add("unread-dot");
        dot.setVisible(!n.read());

        Button toggle = Buttons.ghost(n.read() ? "eye" : "check", n.read() ? "Mark as unread" : "Mark as read", onToggleRead);
        getChildren().addAll(bubble, texts, dot, toggle);
    }
}
