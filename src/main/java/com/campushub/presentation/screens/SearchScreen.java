package com.campushub.presentation.screens;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Banner;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.Card;
import com.campushub.presentation.components.EmptyState;
import com.campushub.presentation.components.FormField;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.components.ResourceCard;
import com.campushub.presentation.components.SearchField;
import com.campushub.presentation.components.TimeBox;
import com.campushub.presentation.demo.ReservationDraft;
import com.campushub.presentation.demo.ResourceItem;
import com.campushub.presentation.demo.ResourceType;
import com.campushub.presentation.demo.SimulatedAvailability;
import com.campushub.presentation.demo.SlotAvailability;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import com.campushub.presentation.util.Formats;
import com.campushub.presentation.util.ResourceFilter;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Screen 7 – Search & Availability. Availability shown here is simulated. */
public class SearchScreen extends BaseScreen {

    private static final String ANY = "Any";

    private final VBox resultsBox = new VBox(14);
    private SearchField query;
    private DatePicker date;
    private TimeBox start;
    private TimeBox end;
    private ComboBox<Object> type;
    private ComboBox<String> capacity;
    private ComboBox<String> equipment;
    private CheckBox accessible;
    private CheckBox availableOnly;
    private FormField timeField;

    public SearchScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        getChildren().add(new PageHeader("Search & Availability",
                "Find a resource that is free on the day and time you need."));

        query = new SearchField("Resource name, building or keyword…");
        date = new DatePicker(LocalDate.now().plusDays(1));
        date.setEditable(false);
        start = new TimeBox(7, 22, LocalTime.of(10, 0));
        end = new TimeBox(7, 22, LocalTime.of(12, 0));
        type = new ComboBox<>();
        type.getItems().add(ANY);
        type.getItems().addAll(java.util.List.of(ResourceType.values()));
        type.setValue(ANY);
        capacity = new ComboBox<>();
        capacity.getItems().addAll(ANY, "2+", "4+", "8+", "20+", "50+", "100+");
        capacity.setValue(ANY);
        equipment = new ComboBox<>();
        equipment.getItems().add(ANY);
        store().resources().stream().flatMap(r -> r.features().stream()).distinct().sorted()
                .forEach(equipment.getItems()::add);
        equipment.setValue(ANY);
        accessible = new CheckBox("Accessible only");
        availableOnly = new CheckBox("Only show available");
        availableOnly.setSelected(true);

        timeField = new FormField("Time", new HBox(8, start, new Label("to"), end));
        Card filters = new Card("Search criteria");
        filters.getChildren().addAll(
                new FormField("Search", query),
                Layouts.equalRow(16, new FormField("Date", date), timeField),
                Layouts.equalRow(16, new FormField("Resource type", type), new FormField("Minimum capacity", capacity),
                        new FormField("Equipment / features", equipment)),
                new HBox(24, accessible, availableOnly),
                new HBox(10, Buttons.primary("Search availability", "search", this::runSearch),
                        Buttons.secondary("Clear filters", "x", this::clearFilters)));
        getChildren().addAll(filters, resultsBox);
        runSearch();
    }

    private void clearFilters() {
        query.clear();
        date.setValue(LocalDate.now().plusDays(1));
        start.setValue(LocalTime.of(10, 0));
        end.setValue(LocalTime.of(12, 0));
        type.setValue(ANY);
        capacity.setValue(ANY);
        equipment.setValue(ANY);
        accessible.setSelected(false);
        availableOnly.setSelected(true);
        timeField.clearError();
        runSearch();
        toast("Filters cleared.", BadgeKind.INFO);
    }

    private void runSearch() {
        LocalDate d = date.getValue();
        LocalTime s = start.getValue();
        LocalTime e = end.getValue();
        if (!timeField.require(d != null && s != null && e != null && e.isAfter(s),
                "Choose a date and make sure the end time is after the start time.")) {
            resultsBox.getChildren().clear();
            return;
        }
        ResourceFilter filter = new ResourceFilter().query(query.getText())
                .type(type.getValue() instanceof ResourceType t ? t : null)
                .minCapacity(ANY.equals(capacity.getValue()) ? 0 : Integer.parseInt(capacity.getValue().replace("+", "")))
                .feature(ANY.equals(equipment.getValue()) ? null : equipment.getValue())
                .accessibleOnly(accessible.isSelected());

        Map<ResourceItem, SlotAvailability> found = new LinkedHashMap<>();
        for (ResourceItem r : store().resources()) {
            if (!filter.test(r)) {
                continue;
            }
            SlotAvailability a = SimulatedAvailability.window(r, d, s, e);
            if (availableOnly.isSelected() && a != SlotAvailability.AVAILABLE) {
                continue;
            }
            found.put(r, a);
        }

        resultsBox.getChildren().clear();
        Label count = new Label(found.size() + (found.size() == 1 ? " result" : " results") + " for "
                + Formats.date(d) + ", " + Formats.range(s, e));
        count.getStyleClass().add("section-title");
        resultsBox.getChildren().add(count);
        if (found.isEmpty()) {
            resultsBox.getChildren().add(new EmptyState("search", "No available resources",
                    "Try another time, relax a filter, or join a waitlist for a fully booked resource.")
                    .withAction(Buttons.secondary("View waitlists", "clock", () -> navigate(ScreenId.WAITLISTS))));
            return;
        }
        TilePane grid = Layouts.tiles(300);
        found.forEach((r, a) -> grid.getChildren().add(new ResourceCard(r, a,
                () -> navigate(ScreenId.RESOURCE_DETAILS, r),
                () -> navigate(ScreenId.CREATE_RESERVATION, new ReservationDraft(r, d, s, e)))));
        resultsBox.getChildren().add(grid);
        resultsBox.getChildren().add(new Banner("Availability is simulated for this GUI demonstration.", BadgeKind.INFO, "info"));
    }
}
