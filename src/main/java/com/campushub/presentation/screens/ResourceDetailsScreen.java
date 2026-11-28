package com.campushub.presentation.screens;

import com.campushub.presentation.components.Banner;
import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.Card;
import com.campushub.presentation.components.EmptyState;
import com.campushub.presentation.components.FeatureTags;
import com.campushub.presentation.components.InfoGrid;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.components.StatusBadge;
import com.campushub.presentation.demo.ReservationDraft;
import com.campushub.presentation.demo.ResourceItem;
import com.campushub.presentation.demo.SimulatedAvailability;
import com.campushub.presentation.demo.SlotAvailability;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import com.campushub.presentation.util.Formats;
import javafx.geometry.Pos;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalTime;

/** Screen 4 – Resource Details. Parameter: {@link ResourceItem} or its id. */
public class ResourceDetailsScreen extends BaseScreen {

    private ResourceItem resource;
    private final VBox availabilityBody = new VBox(12);

    public ResourceDetailsScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        resource = param instanceof ResourceItem r ? store().findResource(r.id()).orElse(r)
                : param instanceof String id ? store().findResource(id).orElse(null) : null;
        if (resource == null) {
            getChildren().add(new EmptyState("search", "Resource not found", "It may have been removed."));
            return;
        }
        ResourceItem r = resource;

        var reserve = Buttons.primary("Reserve this resource", "calendar", () -> navigate(ScreenId.CREATE_RESERVATION,
                new ReservationDraft(r, LocalDate.now().plusDays(1), r.opensAt().plusHours(2), r.opensAt().plusHours(3))));
        reserve.setDisable(r.status() == com.campushub.presentation.demo.ResourceStatus.MAINTENANCE);
        var header = new PageHeader(r.name(), r.type().label() + " · " + r.fullLocation(),
                Buttons.secondary("Back to catalog", "arrow-left", () -> navigate(ScreenId.RESOURCE_CATALOG)), reserve)
                .withTitleNode(StatusBadge.of(r.status()));
        getChildren().add(header);

        if (r.hasMaintenancePlanned()) {
            getChildren().add(new Banner("Maintenance: " + r.maintenanceLabel() + ". The resource cannot be booked during this period.",
                    BadgeKind.WARNING, "alert"));
        }

        Card about = new Card("About this resource");
        Label description = new Label(r.description());
        description.setWrapText(true);
        InfoGrid info = new InfoGrid()
                .add("Type", r.type().label())
                .add("Building", r.building())
                .add("Location", r.location())
                .add("Capacity", r.capacityLabel())
                .add("Operating hours", r.hoursLabel() + " daily")
                .add("Owner / department", r.owner())
                .add("Accessibility", r.accessible() ? "Step-free access" : "Limited accessibility")
                .add("Booking rule", r.requiresApproval() ? "Approval required" : "Instant confirmation");
        about.getChildren().addAll(description, Layouts.divider(), info);

        Card features = new Card("Features & equipment");
        features.getChildren().add(new FeatureTags(r.features()));
        if (r.requiresSafetyTraining()) {
            features.getChildren().add(new Banner("Completed Laboratory Safety training is required to reserve this resource.",
                    BadgeKind.INFO, "shield"));
        }

        Card maintenance = new Card("Maintenance");
        maintenance.getChildren().add(new Label(r.maintenanceLabel()));

        Card availability = new Card("Availability");
        DatePicker picker = new DatePicker(LocalDate.now().plusDays(1));
        picker.setEditable(false);
        picker.valueProperty().addListener((obs, o, n) -> renderAvailability(n));
        HBox pickerRow = new HBox(12, new Label("Date"), picker, Layouts.spacer(), legend());
        pickerRow.setAlignment(Pos.CENTER_LEFT);
        availability.getChildren().addAll(pickerRow, availabilityBody);
        renderAvailability(picker.getValue());

        VBox left = new VBox(20, about, availability);
        VBox right = new VBox(20, features, maintenance);
        getChildren().add(Layouts.mainAndSide(left, right, 340));
    }

    private HBox legend() {
        HBox box = new HBox(14, key("slot-free", "Free"), key("slot-booked", "Booked"), key("slot-closed", "Closed / maintenance"));
        box.setAlignment(Pos.CENTER_RIGHT);
        return box;
    }

    private HBox key(String css, String text) {
        Region swatch = new Region();
        swatch.getStyleClass().addAll("legend-swatch", css);
        Label l = new Label(text);
        l.getStyleClass().addAll("muted", "small");
        HBox box = new HBox(6, swatch, l);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    /** Simulated availability: see {@link SimulatedAvailability}. Real data comes from the Reservations module. */
    private void renderAvailability(LocalDate date) {
        availabilityBody.getChildren().clear();
        if (date == null) {
            return;
        }
        GridPane grid = new GridPane();
        grid.setHgap(6);
        grid.setVgap(6);
        for (int c = 0; c < 4; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(25);
            cc.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(cc);
        }
        int index = 0;
        for (int hour = 8; hour < 20; hour++) {
            SlotAvailability s = SimulatedAvailability.slot(resource, date, hour);
            Label slot = new Label(Formats.time(LocalTime.of(hour, 0)) + "  " + switch (s) {
                case AVAILABLE -> "Free";
                case BOOKED -> "Booked";
                case MAINTENANCE -> "Maintenance";
                case CLOSED -> "Closed";
            });
            slot.setMaxWidth(Double.MAX_VALUE);
            slot.setAlignment(Pos.CENTER_LEFT);
            slot.setPadding(new javafx.geometry.Insets(4, 8, 4, 8));
            slot.getStyleClass().addAll("slot", "small", switch (s) {
                case AVAILABLE -> "slot-free";
                case BOOKED -> "slot-booked";
                default -> "slot-closed";
            });
            if (s == SlotAvailability.AVAILABLE) {
                final int h = hour;
                slot.setCursor(javafx.scene.Cursor.HAND);
                slot.setOnMouseClicked(e -> navigate(ScreenId.CREATE_RESERVATION,
                        new ReservationDraft(resource, date, LocalTime.of(h, 0), LocalTime.of(h + 1, 0))));
            }
            grid.add(slot, index % 4, index / 4);
            index++;
        }
        availabilityBody.getChildren().addAll(grid,
                Layouts.muted("Click a free slot to start a reservation. (Simulated availability – conflict checking comes from the Reservations module.)"));
    }
}
