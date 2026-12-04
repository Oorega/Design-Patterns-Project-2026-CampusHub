package com.campushub.presentation.screens;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.ChipGroup;
import com.campushub.presentation.components.EmptyState;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.ModalDialog;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.components.ReservationCard;
import com.campushub.presentation.components.SearchField;
import com.campushub.presentation.viewmodel.ReservationItem;
import com.campushub.presentation.viewmodel.ReservationStatus;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Screen 9 – My Reservations. */
public class MyReservationsScreen extends BaseScreen {

    private enum Tab { UPCOMING, PAST, CANCELLED, ALL }

    private static final String ANY_STATUS = "Any status";

    private final VBox list = new VBox(10);
    private final Label count = new Label();
    private Tab tab = Tab.UPCOMING;
    private String query = "";
    private ReservationStatus statusFilter;

    public MyReservationsScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        getChildren().add(new PageHeader("My Reservations",
                "Everything you have booked – upcoming, past and cancelled.",
                Buttons.primary("New reservation", "plus", () -> navigate(ScreenId.SEARCH))));

        ChipGroup<Tab> tabs = new ChipGroup<>();
        tabs.add("Upcoming", Tab.UPCOMING).add("Past", Tab.PAST).add("Cancelled / Rejected", Tab.CANCELLED).add("All", Tab.ALL);
        tabs.valueProperty().addListener((obs, o, n) -> {
            tab = n;
            reload();
        });

        SearchField search = new SearchField("Search by resource or purpose…");
        search.setPrefWidth(320);
        search.textProperty().addListener((obs, o, n) -> {
            query = n == null ? "" : n.trim().toLowerCase(Locale.ROOT);
            reload();
        });
        ComboBox<Object> status = new ComboBox<>();
        status.getItems().add(ANY_STATUS);
        status.getItems().addAll(List.of(ReservationStatus.values()));
        status.setValue(ANY_STATUS);
        status.setOnAction(e -> {
            statusFilter = status.getValue() instanceof ReservationStatus s ? s : null;
            reload();
        });

        count.getStyleClass().addAll("muted", "small");
        getChildren().addAll(tabs, Layouts.toolbar(search, status), count, list);
        reload();
    }

    private List<ReservationItem> mine() {
        String userId = ctx.currentUser().id();
        LocalDate today = LocalDate.now();
        return store().reservations().stream()
                .filter(r -> r.userId().equals(userId))
                .filter(r -> switch (tab) {
                    case UPCOMING -> r.status().isActive() && !r.date().isBefore(today);
                    case PAST -> r.status() == ReservationStatus.COMPLETED || r.status() == ReservationStatus.EXPIRED
                            || (r.status().isActive() && r.date().isBefore(today));
                    case CANCELLED -> r.status() == ReservationStatus.CANCELLED || r.status() == ReservationStatus.REJECTED;
                    case ALL -> true;
                })
                .filter(r -> statusFilter == null || r.status() == statusFilter)
                .filter(r -> query.isEmpty() || (r.resourceName() + " " + r.purpose()).toLowerCase(Locale.ROOT).contains(query))
                .sorted(tab == Tab.UPCOMING
                        ? Comparator.comparing(ReservationItem::date).thenComparing(ReservationItem::start)
                        : Comparator.comparing(ReservationItem::date).reversed())
                .toList();
    }

    private void reload() {
        List<ReservationItem> items = mine();
        count.setText(items.size() + (items.size() == 1 ? " reservation" : " reservations"));
        list.getChildren().clear();
        if (items.isEmpty()) {
            list.getChildren().add(new EmptyState("clipboard", "No reservations here",
                    "Nothing matches this view. Try another tab or book a resource.")
                    .withAction(Buttons.primary("Find a resource", "search", () -> navigate(ScreenId.SEARCH))));
            return;
        }
        for (ReservationItem r : items) {
            Node view = Buttons.small(Buttons.secondary("View", "eye", () -> navigate(ScreenId.RESERVATION_DETAILS, r.id())));
            if (r.status().isActive() && !r.date().isBefore(LocalDate.now())) {
                Node cancel = Buttons.small(Buttons.dangerOutline("Cancel", "x", () -> cancel(r)));
                list.getChildren().add(new ReservationCard(r, () -> navigate(ScreenId.RESERVATION_DETAILS, r.id()), view, cancel));
            } else {
                list.getChildren().add(new ReservationCard(r, () -> navigate(ScreenId.RESERVATION_DETAILS, r.id()), view));
            }
        }
    }

    private void cancel(ReservationItem r) {
        if (ModalDialog.confirm(ctx, "Cancel reservation?",
                "Cancel your booking of " + r.resourceName() + " on " + r.date() + " (" + r.timeRange()
                        + ")? The slot will be released for others.", "Cancel reservation", true)) {
            if (succeeded(store().cancelReservation(r.id()))) {
                toast("Reservation cancelled.", BadgeKind.DANGER);
            }
            reload();
        }
    }
}
