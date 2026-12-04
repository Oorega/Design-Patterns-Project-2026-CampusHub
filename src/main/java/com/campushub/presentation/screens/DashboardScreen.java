package com.campushub.presentation.screens;

import com.campushub.presentation.components.ActivityRow;
import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.Card;
import com.campushub.presentation.components.EmptyState;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.components.ReservationCard;
import com.campushub.presentation.components.StatCard;
import com.campushub.presentation.components.StatusBadge;
import com.campushub.presentation.components.UtilizationBar;
import com.campushub.presentation.viewmodel.ApprovalState;
import com.campushub.presentation.viewmodel.ReservationItem;
import com.campushub.presentation.viewmodel.ReservationStatus;
import com.campushub.presentation.viewmodel.ResourceStatus;
import com.campushub.presentation.viewmodel.ResourceType;
import com.campushub.presentation.viewmodel.UserItem;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import com.campushub.presentation.util.Formats;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** Screen 2 – Dashboard. */
public class DashboardScreen extends BaseScreen {

    public DashboardScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        UserItem user = ctx.currentUser();
        List<ReservationItem> mine = store().visibleReservations(user);
        LocalDate today = LocalDate.now();

        long active = mine.stream().filter(r -> r.status().isActive()).count();
        long upcoming = mine.stream().filter(r -> r.status().isActive() && !r.date().isBefore(today)).count();
        long available = store().resources().stream().filter(r -> r.status() == ResourceStatus.AVAILABLE).count();
        long pending = store().approvals().stream().filter(a -> a.state() == ApprovalState.PENDING).count();
        boolean manager = user.role().isManager();

        String firstName = user.name().replace("Dr. ", "").split(" ")[0];
        getChildren().add(new PageHeader("Welcome back, " + firstName + " 👋",
                Formats.LONG_DATE.format(today) + " · " + user.role().label(),
                Buttons.secondary("Search resources", "search", () -> navigate(ScreenId.SEARCH)),
                Buttons.primary("New reservation", "plus", () -> navigate(ScreenId.SEARCH))));

        FlowPane stats = new FlowPane(18, 18);
        stats.getChildren().addAll(
                sized(new StatCard("clipboard", manager ? "Total reservations" : "My reservations",
                        String.valueOf(mine.size()), "All statuses", BadgeKind.PRIMARY)
                        .onClick(() -> navigate(ScreenId.MY_RESERVATIONS))),
                sized(new StatCard("activity", "Active reservations", String.valueOf(active),
                        "Pending, approved or confirmed", BadgeKind.SUCCESS).onClick(() -> navigate(ScreenId.MY_RESERVATIONS))),
                sized(new StatCard("grid", "Available resources", String.valueOf(available),
                        "of " + store().resources().size() + " resources", BadgeKind.INFO).onClick(() -> navigate(ScreenId.RESOURCE_CATALOG))),
                sized(new StatCard("check-circle", "Pending approvals", String.valueOf(pending),
                        manager ? "Waiting for review" : "Campus-wide", BadgeKind.WARNING)
                        .onClick(() -> navigate(manager ? ScreenId.APPROVALS : ScreenId.MY_RESERVATIONS))),
                sized(new StatCard("calendar", "Upcoming reservations", String.valueOf(upcoming),
                        "From today onwards", BadgeKind.PRIMARY).onClick(() -> navigate(ScreenId.CALENDAR))));
        getChildren().add(stats);

        // ---- left column
        VBox left = new VBox(20);
        left.getChildren().addAll(scheduleCard(mine, today), upcomingCard(mine, today));
        // ---- right column
        VBox right = new VBox(20);
        right.getChildren().addAll(quickActions(), utilizationCard(), activityCard());
        getChildren().add(Layouts.mainAndSide(left, right, 380));
    }

    private StatCard sized(StatCard card) {
        card.setPrefWidth(236);
        card.setMinWidth(220);
        return card;
    }

    private Card scheduleCard(List<ReservationItem> mine, LocalDate today) {
        Card card = new Card("Today's schedule", new StatusBadge(Formats.SHORT_DATE.format(today), BadgeKind.PRIMARY));
        List<ReservationItem> todays = mine.stream()
                .filter(r -> r.date().equals(today) && r.status().isActive())
                .sorted(Comparator.comparing(ReservationItem::start)).toList();
        if (todays.isEmpty()) {
            card.getChildren().add(new EmptyState("calendar", "Nothing scheduled today",
                    "You have no active reservations for today."));
        }
        VBox list = new VBox(10);
        for (ReservationItem r : todays) {
            list.getChildren().add(new ReservationCard(r, () -> navigate(ScreenId.RESERVATION_DETAILS, r.id())));
        }
        card.getChildren().add(list);
        return card;
    }

    private Card upcomingCard(List<ReservationItem> mine, LocalDate today) {
        Card card = new Card("Upcoming reservations",
                Buttons.small(Buttons.ghost("chevron-right", "View all", () -> navigate(ScreenId.MY_RESERVATIONS))));
        List<ReservationItem> next = mine.stream()
                .filter(r -> r.status().isActive() && r.date().isAfter(today))
                .sorted(Comparator.comparing(ReservationItem::date).thenComparing(ReservationItem::start))
                .limit(4).toList();
        VBox list = new VBox(10);
        for (ReservationItem r : next) {
            list.getChildren().add(new ReservationCard(r, () -> navigate(ScreenId.RESERVATION_DETAILS, r.id())));
        }
        if (next.isEmpty()) {
            list.getChildren().add(new EmptyState("calendar", "No upcoming reservations", "Book a room or equipment to get started."));
        }
        card.getChildren().add(list);
        return card;
    }

    private Card quickActions() {
        Card card = new Card("Quick actions");
        VBox box = new VBox(10);
        var search = Buttons.primary("Find a resource", "search", () -> navigate(ScreenId.SEARCH));
        var mine = Buttons.secondary("My reservations", "clipboard", () -> navigate(ScreenId.MY_RESERVATIONS));
        var calendar = Buttons.secondary("Open calendar", "calendar", () -> navigate(ScreenId.CALENDAR));
        var wait = Buttons.secondary("Waitlists", "clock", () -> navigate(ScreenId.WAITLISTS));
        for (var b : List.of(search, mine, calendar, wait)) {
            b.setMaxWidth(Double.MAX_VALUE);
        }
        box.getChildren().addAll(search, mine, calendar, wait);
        card.getChildren().add(box);
        return card;
    }

    private Card utilizationCard() {
        Card card = new Card("Resource utilization");
        String[] colors = {null, "bar-teal", "bar-cyan", "bar-primary-2", "bar-coral"};
        int[] values = {84, 67, 61, 52, 76};
        ResourceType[] types = ResourceType.values();
        VBox bars = new VBox(12);
        for (int i = 0; i < types.length; i++) {
            bars.getChildren().add(new UtilizationBar(types[i].plural(), values[i], colors[i]));
        }
        card.getChildren().add(bars);
        return card;
    }

    private Card activityCard() {
        Card card = new Card("Recent activity");
        VBox list = new VBox(12);
        store().activity().stream().limit(6).forEach(a -> list.getChildren().add(new ActivityRow(a)));
        card.getChildren().add(list);
        return card;
    }
}
