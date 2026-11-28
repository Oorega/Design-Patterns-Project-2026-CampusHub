package com.campushub.presentation.components;

import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;

import java.util.function.Function;

/**
 * The one table used by every screen. It grows with its rows (so it lives happily inside the scrolling content
 * area), shows an {@link EmptyState} when there is nothing to list, and offers helpers for text and node columns.
 */
public class DataTable<T> extends TableView<T> {

    private static final double ROW_HEIGHT = 54;
    private static final double HEADER_HEIGHT = 44;

    public DataTable(ObservableList<T> items) {
        this(items, 3);
    }

    public DataTable(ObservableList<T> items, int minRows) {
        super(items);
        getStyleClass().add("data-table");
        setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        setFixedCellSize(ROW_HEIGHT);
        setFocusTraversable(false);
        prefHeightProperty().bind(Bindings.createDoubleBinding(
                () -> Math.max(items.size(), minRows) * ROW_HEIGHT + HEADER_HEIGHT, items));
        setMinHeight(USE_PREF_SIZE);
        setMaxHeight(USE_PREF_SIZE);
    }

    public DataTable<T> empty(String icon, String title, String message) {
        setPlaceholder(new EmptyState(icon, title, message));
        return this;
    }

    public DataTable<T> text(String title, Function<T, String> value, double width) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        column.setPrefWidth(width);
        column.setSortable(false);
        getColumns().add(column);
        return this;
    }

    public DataTable<T> node(String title, Function<T, Node> factory, double width) {
        TableColumn<T, T> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue()));
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(null);
                setGraphic(empty || item == null ? null : factory.apply(item));
            }
        });
        column.setPrefWidth(width);
        column.setSortable(false);
        getColumns().add(column);
        return this;
    }

    /** Row actions: a right-aligned group of icon buttons. */
    public DataTable<T> actions(Function<T, Node[]> factory, double width) {
        return node("", item -> {
            HBox box = new HBox(2, factory.apply(item));
            box.setAlignment(Pos.CENTER_RIGHT);
            return box;
        }, width);
    }
}
