package com.campushub.presentation.screens;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Banner;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.Card;
import com.campushub.presentation.components.EmptyState;
import com.campushub.presentation.components.FormField;
import com.campushub.presentation.components.InfoGrid;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.ModalDialog;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.components.StatusBadge;
import com.campushub.presentation.components.TimeBox;
import com.campushub.presentation.components.TimelineView;
import com.campushub.presentation.components.TimelineView.StepState;
import com.campushub.presentation.viewmodel.ApprovalItem;
import com.campushub.presentation.viewmodel.ReservationItem;
import com.campushub.presentation.viewmodel.ReservationStatus;
import com.campushub.presentation.viewmodel.ResourceItem;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import com.campushub.presentation.util.Formats;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalTime;

/** Screen 10 – Reservation Details. Parameter: reservation id (or a {@link ReservationItem}). */
public class ReservationDetailsScreen extends BaseScreen {

    public ReservationDetailsScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        String id = param instanceof ReservationItem r ? r.id() : param instanceof String s ? s : null;
        ReservationItem r = id == null ? null : store().findReservation(id).orElse(null);
        if (r == null) {
            getChildren().add(new EmptyState("clipboard", "Reservation not found", "It may have been removed."));
            return;
        }
        ResourceItem resource = store().findResource(r.resourceId()).orElse(null);
        boolean active = r.status().isActive();
        boolean future = !r.date().isBefore(LocalDate.now());

        HBox actions = new HBox(10);
        actions.getChildren().add(Buttons.secondary("Back", "arrow-left", () -> ctx.navigation().back()));
        boolean canCheckIn = (r.status() == ReservationStatus.CONFIRMED || r.status() == ReservationStatus.APPROVED)
                && r.date().equals(LocalDate.now()) && !r.isCheckedIn();
        if (canCheckIn) {
            actions.getChildren().add(Buttons.primary("Check in", "log-in", () -> {
                if (succeeded(store().checkIn(r.id()))) {
                    toast("Checked in to " + r.resourceName() + ".");
                }
                ctx.navigation().refresh();
            }));
        }
        if (active && future) {
            actions.getChildren().add(Buttons.secondary("Modify", "edit", () -> modify(r)));
            actions.getChildren().add(Buttons.dangerOutline("Cancel reservation", "x", () -> cancel(r)));
        }
        getChildren().add(new PageHeader("Reservation " + r.id(), r.resourceName() + " · " + Formats.date(r.date()), actions.getChildren().toArray(new javafx.scene.Node[0]))
                .withTitleNode(StatusBadge.of(r.status())));

        Card info = new Card("Reservation information");
        info.getChildren().add(new InfoGrid()
                .add("Reservation ID", r.id())
                .add("Requested by", r.requesterName())
                .add("Date", Formats.date(r.date()))
                .add("Time", r.timeRange() + " (" + Formats.duration(r.start(), r.end()) + ")")
                .add("Purpose", r.purpose())
                .add("Attendees", String.valueOf(r.attendees()))
                .add("Notes", r.notes()));

        Card resourceCard = new Card("Resource",
                Buttons.small(Buttons.secondary("View resource", "eye", () -> {
                    if (resource != null) {
                        navigate(ScreenId.RESOURCE_DETAILS, resource);
                    }
                })));
        if (resource != null) {
            resourceCard.getChildren().add(new InfoGrid()
                    .add("Name", resource.name())
                    .add("Type", resource.type().label())
                    .add("Location", resource.fullLocation())
                    .add("Capacity", resource.capacityLabel())
                    .add("Operating hours", resource.hoursLabel())
                    .add("Owner", resource.owner()));
        } else {
            resourceCard.getChildren().add(Layouts.muted("This resource is no longer in the catalog."));
        }

        VBox left = new VBox(20, info, resourceCard);
        VBox right = new VBox(20, statusCard(r), approvalCard(r), checkInCard(r));
        getChildren().add(Layouts.mainAndSide(left, right, 380));
    }

    private Card statusCard(ReservationItem r) {
        Card card = new Card("Lifecycle");
        TimelineView t = new TimelineView();
        t.step("Submitted", "Request created", StepState.DONE);
        switch (r.status()) {
            case PENDING -> t.step("Awaiting approval", "A manager is reviewing the request", StepState.CURRENT)
                    .step("Confirmed", null, StepState.UPCOMING)
                    .step("Completed", null, StepState.UPCOMING);
            case APPROVED -> t.step("Approved", "Approved by the facility manager", StepState.DONE)
                    .step("Confirmed", "Ready for check-in", StepState.CURRENT)
                    .step("Completed", null, StepState.UPCOMING);
            case CONFIRMED -> t.step("Confirmed", "Slot reserved", StepState.DONE)
                    .step("Check-in", r.isCheckedIn() ? "Checked in at " + Formats.time(r.checkInTime()) : "Check in on the day", StepState.CURRENT)
                    .step("Completed", null, StepState.UPCOMING);
            case COMPLETED -> t.step("Confirmed", null, StepState.DONE)
                    .step("Checked in", r.isCheckedIn() ? Formats.time(r.checkInTime()) : null, StepState.DONE)
                    .step("Completed", "Reservation finished", StepState.DONE);
            case REJECTED -> t.step("Rejected", r.approverNote().isBlank() ? "Rejected by the approver" : r.approverNote(), StepState.FAILED);
            case CANCELLED -> t.step("Cancelled", "The slot was released", StepState.FAILED);
            case EXPIRED -> t.step("Expired", r.noShow() ? "No check-in – recorded as a no-show" : "The booking window passed", StepState.FAILED);
        }
        card.getChildren().add(t);
        return card;
    }

    private Card approvalCard(ReservationItem r) {
        Card card = new Card("Approval information");
        ApprovalItem approval = store().approvals().stream().filter(a -> a.reservationId().equals(r.id())).findFirst().orElse(null);
        if (approval == null) {
            card.getChildren().add(Layouts.muted("This resource confirms bookings instantly – no approval was needed."));
            return card;
        }
        card.getChildren().addAll(
                Layouts.keyValue("Decision", StatusBadge.of(approval.state())),
                Layouts.keyValue("Stage", approval.stageLabel()));
        if (approval.safetyRequired()) {
            card.getChildren().add(Layouts.keyValue("Safety review", new StatusBadge(
                    approval.safetyTrainingComplete() ? "Training valid" : "Training missing",
                    approval.safetyTrainingComplete() ? BadgeKind.SUCCESS : BadgeKind.WARNING)));
        }
        if (!r.approverNote().isBlank()) {
            card.getChildren().add(new Banner(r.approverNote(), BadgeKind.INFO, "info"));
        }
        return card;
    }

    private Card checkInCard(ReservationItem r) {
        Card card = new Card("Check-in");
        if (r.noShow()) {
            card.getChildren().add(new Banner("Marked as a no-show. The slot was released.", BadgeKind.DANGER, "alert"));
        } else if (r.isCheckedIn()) {
            card.getChildren().add(new Banner("Checked in at " + Formats.time(r.checkInTime()) + ".", BadgeKind.SUCCESS, "check-circle"));
        } else {
            card.getChildren().add(Layouts.muted("Check-in opens 15 minutes before the start time. Unclaimed bookings are released 15 minutes after it."));
        }
        return card;
    }

    private void cancel(ReservationItem r) {
        if (ModalDialog.confirm(ctx, "Cancel reservation?", "This will release " + r.resourceName() + " on "
                + Formats.date(r.date()) + ".", "Cancel reservation", true)) {
            if (succeeded(store().cancelReservation(r.id()))) {
                toast("Reservation cancelled.", BadgeKind.DANGER);
            }
            ctx.navigation().refresh();
        }
    }

    private void modify(ReservationItem r) {
        DatePicker date = new DatePicker(r.date());
        TimeBox start = new TimeBox(7, 22, r.start());
        TimeBox end = new TimeBox(7, 22, r.end());
        TextField purpose = new TextField(r.purpose());
        FormField fDate = new FormField("Date", date);
        FormField fTime = new FormField("Time", new HBox(8, start, new Label("to"), end));
        FormField fPurpose = new FormField("Purpose", purpose);
        VBox content = new VBox(12, fDate, fTime, fPurpose);
        boolean saved = ModalDialog.form(ctx, "Modify reservation", content, "Save changes", () -> {
            boolean ok = fDate.require(date.getValue() != null && !date.getValue().isBefore(LocalDate.now()), "Choose today or a later date.");
            ok &= fTime.require(start.getValue() != null && end.getValue() != null && end.getValue().isAfter(start.getValue()),
                    "End time must be after the start time.");
            ok &= fPurpose.require(!purpose.getText().isBlank(), "Purpose is required.");
            return ok;
        });
        if (saved) {
            LocalTime s = start.getValue();
            if (succeeded(store().updateReservation(r.withSchedule(date.getValue(), s, end.getValue(), purpose.getText().trim())))) {
                toast("Reservation updated.");
            }
            ctx.navigation().refresh();
        }
    }
}
