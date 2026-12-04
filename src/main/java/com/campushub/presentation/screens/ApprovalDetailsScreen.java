package com.campushub.presentation.screens;

import com.campushub.presentation.components.Avatar;
import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Banner;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.Card;
import com.campushub.presentation.components.EmptyState;
import com.campushub.presentation.components.InfoGrid;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.components.StatusBadge;
import com.campushub.presentation.components.TimelineView;
import com.campushub.presentation.components.TimelineView.StepState;
import com.campushub.presentation.viewmodel.ApprovalItem;
import com.campushub.presentation.viewmodel.ApprovalState;
import com.campushub.presentation.viewmodel.ResourceItem;
import com.campushub.presentation.viewmodel.TrainingRecord;
import com.campushub.presentation.viewmodel.UserItem;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import com.campushub.presentation.util.Formats;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

/** Screen 12 – Approval Details. Parameter: approval id. */
public class ApprovalDetailsScreen extends BaseScreen {

    public ApprovalDetailsScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        String id = param instanceof ApprovalItem a ? a.id() : param instanceof String s ? s : null;
        ApprovalItem a = id == null ? null : store().findApproval(id).orElse(null);
        if (a == null) {
            getChildren().add(new EmptyState("check-circle", "Request not found", "It may have been removed."));
            return;
        }
        boolean pending = a.state() == ApprovalState.PENDING;
        HBox actions = new HBox(10, Buttons.secondary("Back", "arrow-left", () -> navigate(ScreenId.APPROVALS)));
        if (pending) {
            actions.getChildren().add(Buttons.dangerOutline("Reject", "x-circle", () -> {
                if (ApprovalActions.reject(ctx, a)) {
                    ctx.navigation().refresh();
                }
            }));
            actions.getChildren().add(Buttons.primary("Approve", "check-circle", () -> {
                if (ApprovalActions.approve(ctx, a)) {
                    ctx.navigation().refresh();
                }
            }));
        }
        getChildren().add(new PageHeader("Approval " + a.id(), a.resourceName() + " · requested by " + a.requesterName(),
                actions.getChildren().toArray(new javafx.scene.Node[0])).withTitleNode(StatusBadge.of(a.state())));

        Card request = new Card("Request information");
        request.getChildren().add(new InfoGrid()
                .add("Reservation", a.reservationId())
                .add("Submitted", Formats.dateTime(a.submittedAt()))
                .add("Date", Formats.date(a.date()))
                .add("Time", a.timeRange() + " (" + Formats.duration(a.start(), a.end()) + ")")
                .add("Purpose", a.purpose())
                .add("Attendees", String.valueOf(a.attendees()))
                .add("Approval stage", a.stageLabel()));

        UserItem requester = store().users().stream().filter(u -> u.universityId().equals(a.requesterId())).findFirst().orElse(null);
        Card user = new Card("Requester");
        HBox who = new HBox(12, new Avatar(requester != null ? requester.initials() : "?", 46),
                new VBox(2, Layouts.emphasis(a.requesterName()), Layouts.muted(a.requesterEmail())));
        who.setAlignment(Pos.CENTER_LEFT);
        user.getChildren().addAll(who, Layouts.keyValue("University ID", a.requesterId()),
                Layouts.keyValue("Role", StatusBadge.of(a.requesterRole())));

        ResourceItem resource = store().resources().stream().filter(r -> r.name().equals(a.resourceName())).findFirst().orElse(null);
        Card resourceCard = new Card("Resource");
        resourceCard.getChildren().addAll(Layouts.keyValue("Name", a.resourceName()),
                Layouts.keyValue("Type", a.resourceType().label()),
                Layouts.keyValue("Building", a.building()));
        if (resource != null) {
            resourceCard.getChildren().addAll(Layouts.keyValue("Capacity", resource.capacityLabel()),
                    Layouts.keyValue("Hours", resource.hoursLabel()));
        }

        Card safety = new Card("Safety requirements");
        if (!a.safetyRequired()) {
            safety.getChildren().add(Layouts.muted("This resource has no safety training requirement."));
        } else {
            safety.getChildren().add(a.safetyTrainingComplete()
                    ? new Banner("Required training is complete and valid.", BadgeKind.SUCCESS, "shield")
                    : new Banner("Laboratory Safety training is missing or expired. Consider rejecting or asking the requester to renew it.",
                    BadgeKind.WARNING, "alert"));
            List<TrainingRecord> trainings = requester == null ? List.of() : requester.trainings();
            for (TrainingRecord t : trainings) {
                safety.getChildren().add(Layouts.keyValue(t.name(), new StatusBadge(t.valid() ? "Valid" : "Not valid",
                        t.valid() ? BadgeKind.SUCCESS : BadgeKind.DANGER)));
            }
            safety.getChildren().add(Layouts.muted("Also required: lab coat, goggles and a supervisor present during the session."));
        }

        Card history = new Card("Approval history");
        TimelineView timeline = new TimelineView();
        for (int i = 0; i < a.history().size(); i++) {
            String line = a.history().get(i);
            boolean last = i == a.history().size() - 1;
            boolean rejected = line.startsWith("Rejected");
            timeline.step(line, null, rejected ? StepState.FAILED : (last && pending ? StepState.CURRENT : StepState.DONE));
        }
        history.getChildren().add(timeline);

        VBox left = new VBox(20, request, history, safety);
        VBox right = new VBox(20, user, resourceCard);
        getChildren().add(Layouts.mainAndSide(left, right, 360));
    }
}
