package com.campushub.presentation.screens;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.ChipGroup;
import com.campushub.presentation.components.DataTable;
import com.campushub.presentation.components.ModalDialog;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.components.StatCard;
import com.campushub.presentation.components.StatusBadge;
import com.campushub.presentation.viewmodel.ReservationItem;
import com.campushub.presentation.viewmodel.ReservationStatus;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import com.campushub.presentation.util.Formats;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Screen 14 – Check-In Management (staff / administrator). */
public class CheckInScreen extends BaseScreen {

    private enum View { TODAY, UPCOMING, NO_SHOWS }

    private final ObservableList<ReservationItem> rows = FXCollections.observableArrayList();
    private final HBox stats = new HBox(18);
    private View view = View.TODAY;

    public CheckInScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        getChildren().add(new PageHeader("Check-In Management",
                "Record arrivals and no-shows. Unclaimed reservations are released after the grace period."));
        getChildren().add(stats);

        ChipGroup<View> chips = new ChipGroup<>();
        chips.add("Today's reservations", View.TODAY).add("Upcoming check-ins", View.UPCOMING).add("No-shows", View.NO_SHOWS);
        chips.valueProperty().addListener((obs, o, n) -> {
            view = n;
            reload();
        });
        getChildren().add(chips);

        DataTable<ReservationItem> table = new DataTable<>(rows, 4)
                .empty("log-in", "Nothing here", "No reservations match this view.")
                .text("Resource", ReservationItem::resourceName, 190)
                .text("Reserved by", ReservationItem::requesterName, 170)
                .text("Date", r -> Formats.date(r.date()), 150)
                .text("Time", ReservationItem::timeRange, 120)
                .node("Check-in", r -> r.noShow() ? new StatusBadge("No-show", BadgeKind.DANGER)
                        : r.isCheckedIn() ? new StatusBadge("Checked in " + Formats.time(r.checkInTime()), BadgeKind.SUCCESS)
                        : new StatusBadge("Not checked in", BadgeKind.WARNING), 190)
                .actions(r -> {
                    List<Node> buttons = new ArrayList<>();
                    buttons.add(Buttons.ghost("eye", "View reservation", () -> navigate(ScreenId.RESERVATION_DETAILS, r.id())));
                    boolean open = !r.isCheckedIn() && !r.noShow() && r.status().isActive();
                    if (open && !r.date().isAfter(LocalDate.now())) {
                        buttons.add(Buttons.small(Buttons.primary("Check in", "log-in", () -> {
                            if (ModalDialog.confirm(ctx, "Check in?", "Check in " + r.requesterName() + " for "
                                    + r.resourceName() + "?", "Check in", false)
                                    && succeeded(store().checkIn(r.id()))) {
                                toast(r.requesterName() + " checked in.");
                            }
                            reload();
                        })));
                        buttons.add(Buttons.small(Buttons.dangerOutline("No-show", "alert", () -> {
                            if (ModalDialog.confirm(ctx, "Record no-show?", r.requesterName() + " did not arrive for "
                                    + r.resourceName() + ". The reservation will be released.", "Record no-show", true)) {
                                if (succeeded(store().markNoShow(r.id()))) {
                                    toast("No-show recorded. The slot was released.", BadgeKind.WARNING);
                                }
                                reload();
                            }
                        })));
                    }
                    return buttons.toArray(new Node[0]);
                }, 270);
        getChildren().add(table);
        reload();
    }

    private void reload() {
        LocalDate today = LocalDate.now();
        rows.setAll(store().reservations().stream()
                .filter(r -> switch (view) {
                    case TODAY -> r.date().equals(today) && (r.status().isActive() || r.isCheckedIn() || r.noShow());
                    case UPCOMING -> r.date().isAfter(today) && r.status().isActive();
                    case NO_SHOWS -> r.noShow();
                })
                .sorted(Comparator.comparing(ReservationItem::date).thenComparing(ReservationItem::start))
                .toList());

        long todayCount = store().reservations().stream()
                .filter(r -> r.date().equals(today) && (r.status().isActive() || r.isCheckedIn() || r.noShow())).count();
        long checked = store().reservations().stream().filter(r -> r.date().equals(today) && r.isCheckedIn()).count();
        long waiting = store().reservations().stream()
                .filter(r -> r.date().equals(today) && r.status().isActive() && !r.isCheckedIn()).count();
        long noShows = store().reservations().stream().filter(ReservationItem::noShow).count();
        stats.getChildren().setAll(stat("calendar", "Today", todayCount, BadgeKind.PRIMARY),
                stat("check-circle", "Checked in", checked, BadgeKind.SUCCESS),
                stat("clock", "Awaiting check-in", waiting, BadgeKind.WARNING),
                stat("alert", "No-shows (all time)", noShows, BadgeKind.DANGER));
    }

    private StatCard stat(String icon, String label, long value, BadgeKind kind) {
        StatCard card = new StatCard(icon, label, String.valueOf(value), null, kind);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    @SuppressWarnings("unused")
    private static boolean isConfirmed(ReservationItem r) {
        return r.status() == ReservationStatus.CONFIRMED;
    }
}
