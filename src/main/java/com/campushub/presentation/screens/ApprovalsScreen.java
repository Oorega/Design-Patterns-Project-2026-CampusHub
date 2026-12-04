package com.campushub.presentation.screens;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.ChipGroup;
import com.campushub.presentation.components.DataTable;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.components.StatCard;
import com.campushub.presentation.components.StatusBadge;
import com.campushub.presentation.viewmodel.ApprovalItem;
import com.campushub.presentation.viewmodel.ApprovalState;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import com.campushub.presentation.util.Formats;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/** Screen 11 – Approval Management (staff / administrator). */
public class ApprovalsScreen extends BaseScreen {

    private final ObservableList<ApprovalItem> rows = FXCollections.observableArrayList();
    private ApprovalState filter = ApprovalState.PENDING;
    private HBoxHolder stats;

    private static final class HBoxHolder {
        final javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(18);
    }

    public ApprovalsScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        getChildren().add(new PageHeader("Approval Management",
                "Review reservation requests, including laboratory safety reviews."));

        stats = new HBoxHolder();
        getChildren().add(stats.box);

        ChipGroup<ApprovalState> chips = new ChipGroup<>();
        chips.add("Pending", ApprovalState.PENDING).add("Approved", ApprovalState.APPROVED)
                .add("Rejected", ApprovalState.REJECTED).add("All", null);
        chips.valueProperty().addListener((obs, o, n) -> {
            filter = n;
            reload();
        });
        getChildren().add(chips);

        DataTable<ApprovalItem> table = new DataTable<>(rows, 4)
                .empty("check-circle", "No requests", "There are no requests in this view.")
                .node("Requester", a -> {
                    Label name = new Label(a.requesterName());
                    name.getStyleClass().add("emphasis");
                    Label role = new Label(a.requesterRole().label());
                    role.getStyleClass().addAll("muted", "small");
                    return new VBox(1, name, role);
                }, 170)
                .node("Resource", a -> {
                    Label name = new Label(a.resourceName());
                    name.getStyleClass().add("emphasis");
                    Label type = new Label(a.resourceType().label());
                    type.getStyleClass().addAll("muted", "small");
                    return new VBox(1, name, type);
                }, 180)
                .node("When", a -> {
                    Label date = new Label(Formats.date(a.date()));
                    Label time = new Label(a.timeRange());
                    time.getStyleClass().addAll("muted", "small");
                    return new VBox(1, date, time);
                }, 150)
                .text("Stage", ApprovalItem::stageLabel, 190)
                .node("Safety", a -> !a.safetyRequired()
                        ? new Label("–")
                        : new StatusBadge(a.safetyTrainingComplete() ? "Training valid" : "Training missing",
                        a.safetyTrainingComplete() ? BadgeKind.SUCCESS : BadgeKind.WARNING), 140)
                .node("Status", a -> StatusBadge.of(a.state()), 110)
                .actions(a -> {
                    List<Node> buttons = new ArrayList<>();
                    buttons.add(Buttons.ghost("eye", "View details", () -> navigate(ScreenId.APPROVAL_DETAILS, a.id())));
                    if (a.state() == ApprovalState.PENDING) {
                        buttons.add(Buttons.ghost("check-circle", "Approve", () -> {
                            if (ApprovalActions.approve(ctx, a)) {
                                reload();
                            }
                        }));
                        buttons.add(Buttons.ghost("x-circle", "Reject", () -> {
                            if (ApprovalActions.reject(ctx, a)) {
                                reload();
                            }
                        }));
                    }
                    return buttons.toArray(new Node[0]);
                }, 130);
        getChildren().add(table);
        reload();
    }

    private void reload() {
        rows.setAll(store().approvals().stream().filter(a -> filter == null || a.state() == filter).toList());
        stats.box.getChildren().clear();
        for (var entry : List.of(
                new Object[]{"Pending", ApprovalState.PENDING, "clock", BadgeKind.WARNING},
                new Object[]{"Approved", ApprovalState.APPROVED, "check-circle", BadgeKind.SUCCESS},
                new Object[]{"Rejected", ApprovalState.REJECTED, "x-circle", BadgeKind.DANGER})) {
            long n = store().approvals().stream().filter(a -> a.state() == entry[1]).count();
            StatCard card = new StatCard((String) entry[2], entry[0] + " requests", String.valueOf(n), null, (BadgeKind) entry[3]);
            javafx.scene.layout.HBox.setHgrow(card, javafx.scene.layout.Priority.ALWAYS);
            card.setMaxWidth(Double.MAX_VALUE);
            stats.box.getChildren().add(card);
        }
    }
}
