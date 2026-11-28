package com.campushub.presentation.components;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

/** Small helpers so screens do not repeat the same layout boilerplate. */
public final class Layouts {

    private Layouts() {
    }

    /** Row whose children share the width equally. */
    public static HBox equalRow(double spacing, Node... children) {
        HBox row = new HBox(spacing, children);
        for (Node n : children) {
            HBox.setHgrow(n, Priority.ALWAYS);
            if (n instanceof Region r) {
                r.setMaxWidth(Double.MAX_VALUE);
                r.setPrefWidth(0);
            }
        }
        return row;
    }

    /** Two columns: main content (grows) and a fixed-width side column. */
    public static HBox mainAndSide(Node main, Node side, double sideWidth) {
        HBox row = new HBox(20, main, side);
        HBox.setHgrow(main, Priority.ALWAYS);
        if (main instanceof Region r) {
            r.setMaxWidth(Double.MAX_VALUE);
        }
        if (side instanceof Region r) {
            r.setPrefWidth(sideWidth);
            r.setMinWidth(sideWidth);
            r.setMaxWidth(sideWidth);
        }
        row.setAlignment(Pos.TOP_LEFT);
        return row;
    }

    /** Wrapping grid of equally sized tiles (responsive card grid). */
    public static TilePane tiles(double tileWidth) {
        TilePane pane = new TilePane(18, 18);
        pane.setPrefTileWidth(tileWidth);
        pane.setTileAlignment(Pos.TOP_LEFT);
        return pane;
    }

    /** Horizontal toolbar that wraps its children on narrow windows. */
    public static javafx.scene.layout.FlowPane toolbar(Node... children) {
        javafx.scene.layout.FlowPane pane = new javafx.scene.layout.FlowPane(12, 10, children);
        pane.setAlignment(Pos.CENTER_LEFT);
        return pane;
    }

    public static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    public static Label muted(String text) {
        Label l = new Label(text);
        l.getStyleClass().addAll("muted", "small");
        l.setWrapText(true);
        return l;
    }

    public static Label emphasis(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("emphasis");
        l.setWrapText(true);
        return l;
    }

    public static Label section(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("section-title");
        return l;
    }

    /** "Label ........ value" row used in summaries. */
    public static HBox keyValue(String key, Node value) {
        Label k = new Label(key);
        k.getStyleClass().addAll("muted");
        HBox row = new HBox(10, k, spacer(), value);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    public static HBox keyValue(String key, String value) {
        Label v = new Label(value);
        v.getStyleClass().add("emphasis");
        return keyValue(key, v);
    }

    public static VBox divider() {
        VBox v = new VBox();
        v.getStyleClass().add("divider");
        return v;
    }
}
