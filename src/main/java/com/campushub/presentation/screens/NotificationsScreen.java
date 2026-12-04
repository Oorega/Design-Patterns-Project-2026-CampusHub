package com.campushub.presentation.screens;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.ChipGroup;
import com.campushub.presentation.components.EmptyState;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.ModalDialog;
import com.campushub.presentation.components.NotificationRow;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.viewmodel.NotificationCategory;
import com.campushub.presentation.viewmodel.NotificationItem;
import com.campushub.presentation.navigation.AppContext;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;

/** Screen 15 – Notifications. */
public class NotificationsScreen extends BaseScreen {

    private final VBox list = new VBox(10);
    private final Label summary = new Label();
    private NotificationCategory category;
    private boolean unreadOnly;

    public NotificationsScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        getChildren().add(new PageHeader("Notifications", "Updates about your reservations, approvals and waitlists.",
                Buttons.secondary("Mark all as read", "check", () -> {
                    store().markAllNotificationsRead();
                    toast("All notifications marked as read.", BadgeKind.INFO);
                    reload();
                }),
                Buttons.dangerOutline("Clear all", "trash", () -> {
                    if (ModalDialog.confirm(ctx, "Clear notifications?", "All notifications will be removed.", "Clear all", true)) {
                        store().clearNotifications();
                        toast("Notifications cleared.", BadgeKind.INFO);
                        reload();
                    }
                })));

        ChipGroup<NotificationCategory> chips = new ChipGroup<>();
        chips.add("All", null);
        for (NotificationCategory c : NotificationCategory.values()) {
            chips.add(c.label(), c);
        }
        chips.valueProperty().addListener((obs, o, n) -> {
            category = n;
            reload();
        });
        ChipGroup<Boolean> readFilter = new ChipGroup<>();
        readFilter.add("All", false).add("Unread only", true);
        readFilter.valueProperty().addListener((obs, o, n) -> {
            unreadOnly = Boolean.TRUE.equals(n);
            reload();
        });
        summary.getStyleClass().addAll("muted", "small");
        getChildren().addAll(Layouts.toolbar(chips, readFilter), summary, list);
        reload();
    }

    private void reload() {
        List<NotificationItem> items = store().notifications().stream()
                .filter(n -> category == null || n.category() == category)
                .filter(n -> !unreadOnly || !n.read()).toList();
        long unread = store().notifications().stream().filter(n -> !n.read()).count();
        summary.setText(unread + " unread · " + store().notifications().size() + " total");
        list.getChildren().clear();
        if (items.isEmpty()) {
            list.getChildren().add(new EmptyState("bell", "You're all caught up", "There are no notifications to show."));
            return;
        }
        for (NotificationItem n : items) {
            list.getChildren().add(new NotificationRow(n, () -> {
                store().setNotificationRead(n.id(), !n.read());
                reload();
            }));
        }
    }
}
