package com.campushub.presentation.screens;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Banner;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.ChipGroup;
import com.campushub.presentation.components.EmptyState;
import com.campushub.presentation.components.Icon;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.ModalDialog;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.components.StatusBadge;
import com.campushub.presentation.demo.ReservationDraft;
import com.campushub.presentation.demo.WaitlistItem;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

/** Screen 13 – Waitlists (simulated queue positions). */
public class WaitlistScreen extends BaseScreen {

    private final VBox list = new VBox(12);
    private Boolean joinedOnly;

    public WaitlistScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        getChildren().add(new PageHeader("Waitlists",
                "Join the queue for fully booked slots. The first eligible person in the queue is offered a freed slot.",
                Buttons.secondary("Find another time", "search", () -> navigate(ScreenId.SEARCH))));
        getChildren().add(new Banner("Fairness policy: first eligible user in the queue gets the slot and has 30 minutes to confirm.",
                BadgeKind.INFO, "info"));
        ChipGroup<Boolean> chips = new ChipGroup<>();
        chips.add("All slots", null).add("My waitlists", Boolean.TRUE).add("Available to join", Boolean.FALSE);
        chips.valueProperty().addListener((obs, o, n) -> {
            joinedOnly = n;
            reload();
        });
        getChildren().addAll(chips, list);
        reload();
    }

    private void reload() {
        list.getChildren().clear();
        List<WaitlistItem> items = store().waitlist().stream()
                .filter(w -> joinedOnly == null || w.joined() == joinedOnly).toList();
        if (items.isEmpty()) {
            list.getChildren().add(new EmptyState("clock", "No waitlist entries", "Nothing to show in this view."));
            return;
        }
        for (WaitlistItem w : items) {
            list.getChildren().add(row(w));
        }
    }

    private HBox row(WaitlistItem w) {
        StackPane bubble = new StackPane(new Icon(w.type().icon(), 22).tint("tint-primary"));
        bubble.getStyleClass().addAll("icon-bubble", "tone-primary");
        Label name = new Label(w.resourceName());
        name.getStyleClass().add("card-title");
        Label slot = new Label(w.slotLabel());
        slot.getStyleClass().addAll("muted");
        VBox texts = new VBox(2, name, slot);
        HBox.setHgrow(texts, Priority.ALWAYS);

        VBox queue = new VBox(1);
        queue.setAlignment(Pos.CENTER);
        queue.setMinWidth(110);
        Label pos = new Label(w.joined() ? "#" + w.position() : "–");
        pos.getStyleClass().add("stat-value");
        Label of = new Label(w.joined() ? "of " + w.queueSize() + " in queue" : w.queueSize() + " waiting");
        of.getStyleClass().addAll("muted", "small");
        queue.getChildren().addAll(pos, of);

        VBox status = new VBox(6);
        status.setMinWidth(140);
        status.getChildren().add(w.slotAvailable()
                ? new StatusBadge("Slot available", BadgeKind.SUCCESS)
                : new StatusBadge(w.joined() ? "Waiting" : "Fully booked", w.joined() ? BadgeKind.INFO : BadgeKind.WARNING));

        HBox actions = new HBox(8);
        actions.setAlignment(Pos.CENTER_RIGHT);
        if (w.slotAvailable() && w.joined()) {
            actions.getChildren().add(Buttons.primary("Reserve now", "calendar", () -> store().findResource(w.resourceId())
                    .ifPresent(r -> navigate(ScreenId.CREATE_RESERVATION, new ReservationDraft(r, w.date(), w.start(), w.end())))));
        }
        if (w.joined()) {
            actions.getChildren().add(Buttons.dangerOutline("Leave", "x", () -> {
                if (ModalDialog.confirm(ctx, "Leave waitlist?", "You will lose your place (#" + w.position() + ") for "
                        + w.resourceName() + ".", "Leave waitlist", true)) {
                    store().leaveWaitlist(w.id());
                    toast("You left the waitlist.", BadgeKind.INFO);
                    reload();
                }
            }));
        } else {
            actions.getChildren().add(Buttons.primary("Join waitlist", "plus", () -> {
                store().joinWaitlist(w.id());
                toast("You joined the waitlist for " + w.resourceName() + ".");
                reload();
            }));
        }

        HBox row = new HBox(16, bubble, texts, queue, status, actions);
        row.getStyleClass().add("row-item");
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }
}
