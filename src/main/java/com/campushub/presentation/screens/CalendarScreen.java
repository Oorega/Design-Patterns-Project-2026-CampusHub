package com.campushub.presentation.screens;

import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.Card;
import com.campushub.presentation.components.ChipGroup;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.viewmodel.ReservationItem;
import com.campushub.presentation.viewmodel.ReservationStatus;
import com.campushub.presentation.viewmodel.ResourceItem;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import com.campushub.presentation.util.Formats;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Screen 16 – Calendar with month, week and day views. Reservation colours follow the status palette. */
public class CalendarScreen extends BaseScreen {

    private enum Mode { MONTH, WEEK, DAY }

    private final VBox body = new VBox();
    private final Label title = new Label();
    private final ChipGroup<Mode> modes = new ChipGroup<>();
    private LocalDate anchor = LocalDate.now();
    private Mode mode = Mode.MONTH;
    private ResourceItem resourceFilter;

    public CalendarScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        getChildren().add(new PageHeader("Calendar",
                "Reservations by month, week or day. Colours show the booking status.",
                Buttons.primary("New reservation", "plus", () -> navigate(ScreenId.SEARCH))));

        modes.add("Month", Mode.MONTH).add("Week", Mode.WEEK).add("Day", Mode.DAY);
        modes.valueProperty().addListener((obs, o, n) -> {
            mode = n;
            render();
        });

        ComboBox<ResourceItem> resources = new ComboBox<>();
        resources.getItems().add(null);
        resources.getItems().addAll(store().resources());
        resources.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(ResourceItem r) {
                return r == null ? "All resources" : r.name();
            }

            @Override
            public ResourceItem fromString(String s) {
                return null;
            }
        });
        resources.setValue(null);
        resources.setPrefWidth(210);
        resources.setOnAction(e -> {
            resourceFilter = resources.getValue();
            render();
        });

        title.getStyleClass().add("card-title");
        title.setMinWidth(210);
        title.setAlignment(Pos.CENTER);
        HBox nav = new HBox(6, Buttons.ghost("chevron-left", "Previous", () -> shift(-1)), title,
                Buttons.ghost("chevron-right", "Next", () -> shift(1)),
                Buttons.small(Buttons.secondary("Today", null, () -> {
                    anchor = LocalDate.now();
                    render();
                })));
        nav.setAlignment(Pos.CENTER_LEFT);

        HBox bar = new HBox(16, nav, Layouts.spacer(), resources, modes);
        bar.setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(bar, legend(), body);
        render();
    }

    private HBox legend() {
        HBox box = new HBox(16);
        box.setAlignment(Pos.CENTER_LEFT);
        for (ReservationStatus s : List.of(ReservationStatus.CONFIRMED, ReservationStatus.APPROVED,
                ReservationStatus.PENDING, ReservationStatus.COMPLETED, ReservationStatus.CANCELLED)) {
            Region swatch = new Region();
            swatch.getStyleClass().addAll("legend-swatch", s.calendarStyle());
            Label l = new Label(s.label());
            l.getStyleClass().addAll("muted", "small");
            HBox item = new HBox(6, swatch, l);
            item.setAlignment(Pos.CENTER_LEFT);
            box.getChildren().add(item);
        }
        return box;
    }

    private void shift(int direction) {
        anchor = switch (mode) {
            case MONTH -> anchor.plusMonths(direction);
            case WEEK -> anchor.plusWeeks(direction);
            case DAY -> anchor.plusDays(direction);
        };
        render();
    }

    private List<ReservationItem> eventsOn(LocalDate day) {
        return store().visibleReservations(ctx.currentUser()).stream()
                .filter(r -> r.date().equals(day))
                .filter(r -> resourceFilter == null || r.resourceId().equals(resourceFilter.id()))
                .sorted(Comparator.comparing(ReservationItem::start)).toList();
    }

    private void render() {
        body.getChildren().clear();
        switch (mode) {
            case MONTH -> {
                title.setText(Formats.MONTH_YEAR.format(anchor));
                body.getChildren().add(month());
            }
            case WEEK -> {
                LocalDate first = anchor.with(DayOfWeek.MONDAY);
                title.setText(Formats.SHORT_DATE.format(first) + " – " + Formats.SHORT_DATE.format(first.plusDays(6)));
                body.getChildren().add(week(first));
            }
            case DAY -> {
                title.setText(Formats.DATE.format(anchor));
                body.getChildren().add(day());
            }
        }
    }

    private Label chip(ReservationItem r, boolean withTime) {
        Label chip = new Label((withTime ? r.start().toString() + " " : "") + r.resourceName());
        chip.getStyleClass().addAll("event-chip", r.status().calendarStyle());
        chip.setMaxWidth(Double.MAX_VALUE);
        chip.setOnMouseClicked(e -> navigate(ScreenId.RESERVATION_DETAILS, r.id()));
        chip.setTooltip(new javafx.scene.control.Tooltip(r.resourceName() + "\n" + r.timeRange() + "\n"
                + r.purpose() + "\n" + r.status().label()));
        return chip;
    }

    private GridPane month() {
        GridPane grid = new GridPane();
        grid.getStyleClass().add("cal-grid");
        for (int c = 0; c < 7; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / 7);
            cc.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(cc);
            Label h = new Label(DayOfWeek.of(c + 1).getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
            h.getStyleClass().add("cal-header");
            h.setMaxWidth(Double.MAX_VALUE);
            grid.add(h, c, 0);
        }
        LocalDate first = anchor.withDayOfMonth(1);
        LocalDate cursor = first.with(DayOfWeek.MONDAY);
        if (cursor.isAfter(first)) {
            cursor = cursor.minusWeeks(1);
        }
        int rows = (int) Math.ceil((first.getDayOfWeek().getValue() - 1 + first.lengthOfMonth()) / 7.0);
        grid.getRowConstraints().add(new RowConstraints());   // header row keeps its natural height
        for (int r = 0; r < rows; r++) {
            grid.getRowConstraints().add(new RowConstraints(112));
            for (int c = 0; c < 7; c++) {
                LocalDate d = cursor.plusDays(r * 7L + c);
                grid.add(monthCell(d, d.getMonth() == anchor.getMonth()), c, r + 1);
            }
        }
        return grid;
    }

    private VBox monthCell(LocalDate d, boolean inMonth) {
        VBox cell = new VBox(3);
        cell.getStyleClass().add("cal-cell");
        if (!inMonth) {
            cell.getStyleClass().add("cal-cell-muted");
        }
        boolean today = d.equals(LocalDate.now());
        if (today) {
            cell.getStyleClass().add("cal-cell-today");
        }
        Label num = new Label(String.valueOf(d.getDayOfMonth()));
        num.getStyleClass().add(today ? "cal-today-number" : "cal-day-number");
        cell.getChildren().add(num);
        List<ReservationItem> events = eventsOn(d);
        for (int i = 0; i < Math.min(2, events.size()); i++) {
            cell.getChildren().add(chip(events.get(i), false));
        }
        if (events.size() > 2) {
            Label more = new Label("+" + (events.size() - 2) + " more");
            more.getStyleClass().addAll("muted", "small");
            more.setCursor(javafx.scene.Cursor.HAND);
            more.setOnMouseClicked(e -> openDay(d));
            cell.getChildren().add(more);
        }
        cell.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                openDay(d);
            }
        });
        return cell;
    }

    /** Switches to the day view for {@code d}; selecting the chip fires the listener that re-renders. */
    private void openDay(LocalDate d) {
        anchor = d;
        modes.select(Mode.DAY);
    }

    private GridPane week(LocalDate first) {
        GridPane grid = new GridPane();
        grid.getStyleClass().add("cal-grid");
        for (int c = 0; c < 7; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / 7);
            cc.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(cc);
            LocalDate d = first.plusDays(c);
            Label h = new Label(DayOfWeek.of(c + 1).getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + d.getDayOfMonth());
            h.getStyleClass().add("cal-header");
            h.setMaxWidth(Double.MAX_VALUE);
            grid.add(h, c, 0);
            VBox cell = new VBox(4);
            cell.getStyleClass().add("cal-cell");
            if (d.equals(LocalDate.now())) {
                cell.getStyleClass().add("cal-cell-today");
            }
            cell.setMinHeight(380);
            for (ReservationItem r : eventsOn(d)) {
                cell.getChildren().add(chip(r, true));
            }
            if (cell.getChildren().isEmpty()) {
                cell.getChildren().add(Layouts.muted("No bookings"));
            }
            grid.add(cell, c, 1);
        }
        return grid;
    }

    private Card day() {
        Card card = new Card(Formats.LONG_DATE.format(anchor));
        VBox hours = new VBox(0);
        List<ReservationItem> events = eventsOn(anchor);
        for (int hour = 8; hour < 21; hour++) {
            final int h = hour;
            Label time = new Label(String.format("%02d:00", hour));
            time.getStyleClass().addAll("muted", "small");
            time.setMinWidth(56);
            VBox slot = new VBox(4);
            events.stream().filter(r -> r.start().getHour() == h).forEach(r -> {
                Label c = chip(r, false);
                c.setText(r.timeRange() + " · " + r.resourceName() + " · " + r.requesterName() + " · " + r.status().label());
                slot.getChildren().add(c);
            });
            HBox row = new HBox(10, time, slot);
            HBox.setHgrow(slot, Priority.ALWAYS);
            row.setPadding(new javafx.geometry.Insets(8, 0, 8, 0));
            row.setStyle("-fx-border-color: transparent transparent rgba(44,66,104,0.08) transparent;");
            row.setMinHeight(44);
            hours.getChildren().add(row);
        }
        card.getChildren().add(hours);
        if (events.isEmpty()) {
            card.getChildren().add(Layouts.muted("No reservations on this day."));
        }
        return card;
    }
}
