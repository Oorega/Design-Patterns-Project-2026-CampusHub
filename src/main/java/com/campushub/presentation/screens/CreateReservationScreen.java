package com.campushub.presentation.screens;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Banner;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.ModalDialog;
import com.campushub.presentation.components.Card;
import com.campushub.presentation.components.EmptyState;
import com.campushub.presentation.components.FeatureTags;
import com.campushub.presentation.components.FormField;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.components.StatusBadge;
import com.campushub.presentation.components.TimeBox;
import com.campushub.presentation.viewmodel.ReservationDraft;
import com.campushub.presentation.viewmodel.ResourceItem;
import com.campushub.presentation.viewmodel.ResourceStatus;
import com.campushub.presentation.viewmodel.UserItem;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import com.campushub.presentation.util.Formats;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Screen 8 – Create Reservation. Parameter: {@link ReservationDraft} (or a {@link ResourceItem}).
 * Submitting only adds a sample reservation; no conflict or eligibility check is performed in the GUI phase.
 */
public class CreateReservationScreen extends BaseScreen {

    private final VBox summary = new VBox(12);
    private ResourceItem resource;
    private DatePicker date;
    private TimeBox start;
    private TimeBox end;
    private Spinner<Integer> attendees;
    private TextField purpose;

    public CreateReservationScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        ReservationDraft draft = param instanceof ReservationDraft d ? d
                : param instanceof ResourceItem r ? new ReservationDraft(r, LocalDate.now().plusDays(1), LocalTime.of(10, 0), LocalTime.of(11, 0))
                : null;
        getChildren().add(new PageHeader("Create Reservation", "Choose a resource, pick a time and tell us what you need it for."));

        ComboBox<ResourceItem> picker = new ComboBox<>();
        picker.getItems().addAll(store().resources().stream().filter(r -> r.status() != ResourceStatus.MAINTENANCE).toList());
        picker.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(ResourceItem r) {
                return r == null ? "" : r.name() + " – " + r.building();
            }

            @Override
            public ResourceItem fromString(String s) {
                return null;
            }
        });
        if (draft != null) {
            resource = draft.resource();
            picker.getItems().stream().filter(r -> r.id().equals(resource.id())).findFirst().ifPresent(picker::setValue);
        }
        date = new DatePicker(draft != null ? draft.date() : LocalDate.now().plusDays(1));
        date.setEditable(false);
        start = new TimeBox(7, 22, draft != null ? draft.start() : LocalTime.of(10, 0));
        end = new TimeBox(7, 22, draft != null ? draft.end() : LocalTime.of(11, 0));
        attendees = new Spinner<>(1, 500, 2);
        attendees.setEditable(true);
        purpose = new TextField();
        purpose.setPromptText("e.g. Group study for Data Structures");
        TextArea notes = new TextArea();
        notes.setPrefRowCount(3);
        notes.setWrapText(true);
        notes.setPromptText("Additional requirements, accessibility needs, equipment to set up…");

        FormField fResource = new FormField("Resource", picker);
        FormField fDate = new FormField("Date", date);
        HBox times = new HBox(8, start, new Label("to"), end);
        FormField fTime = new FormField("Time", times);
        FormField fAttendees = new FormField("Number of attendees", attendees);
        FormField fPurpose = new FormField("Purpose", purpose);
        FormField fNotes = new FormField("Additional information (optional)", notes);

        Card form = new Card("Reservation details");
        form.getChildren().addAll(fResource, Layouts.equalRow(16, fDate, fTime), fAttendees, fPurpose, fNotes);

        Runnable refresh = this::renderSummary;
        picker.valueProperty().addListener((obs, o, n) -> {
            resource = n;
            refresh.run();
        });
        date.valueProperty().addListener((obs, o, n) -> refresh.run());
        start.valueProperty().addListener((obs, o, n) -> refresh.run());
        end.valueProperty().addListener((obs, o, n) -> refresh.run());

        Card summaryCard = new Card("Booking summary");
        summaryCard.getChildren().add(summary);
        var submit = Buttons.primary("Submit reservation", "send", () -> {
            boolean ok = fResource.require(resource != null, "Please choose a resource.");
            ok &= fDate.require(date.getValue() != null && !date.getValue().isBefore(LocalDate.now()),
                    "Please choose today or a future date.");
            ok &= fTime.require(start.getValue() != null && end.getValue() != null && end.getValue().isAfter(start.getValue()),
                    "End time must be after the start time.");
            ok &= fPurpose.require(!purpose.getText().isBlank(), "Please describe the purpose of the booking.");
            ok &= fAttendees.require(resource == null || attendees.getValue() == null
                            || attendees.getValue() <= resource.capacity(),
                    "This resource holds at most " + (resource == null ? 0 : resource.capacity()) + ".");
            if (!ok) {
                toast("Please fix the highlighted fields.", BadgeKind.DANGER);
                return;
            }
            UserItem user = ctx.currentUser();
            var result = store().createReservation(user, resource, date.getValue(), start.getValue(), end.getValue(),
                    purpose.getText().trim(), attendees.getValue(), notes.getText().trim());
            if (!result.isOk()) {
                toast(result.error(), BadgeKind.DANGER);
                if (result.error().contains("waitlist")
                        && ModalDialog.confirm(ctx, "Join the waitlist?", "This slot is taken. We will notify you if it becomes free again.",
                        "Join waitlist", false)) {
                    var joined = store().joinWaitlist(resource, date.getValue(), start.getValue(), end.getValue());
                    toast(joined.isOk() ? "You joined the waitlist." : joined.error(), joined.isOk() ? BadgeKind.SUCCESS : BadgeKind.DANGER);
                    if (joined.isOk()) {
                        navigate(ScreenId.WAITLISTS);
                    }
                }
                return;
            }
            var created = result.value();
            toast(created.status().label().equals("Confirmed")
                    ? "Reservation confirmed for " + resource.name() + "."
                    : "Reservation submitted – waiting for approval.");
            navigate(ScreenId.RESERVATION_DETAILS, created.id());
        });
        submit.setMaxWidth(Double.MAX_VALUE);
        var cancel = Buttons.secondary("Cancel", null, () -> ctx.navigation().back());
        cancel.setMaxWidth(Double.MAX_VALUE);
        VBox side = new VBox(20, summaryCard, new VBox(10, submit, cancel));
        getChildren().add(Layouts.mainAndSide(form, side, 380));
        renderSummary();
    }

    private void renderSummary() {
        summary.getChildren().clear();
        if (resource == null) {
            summary.getChildren().add(new EmptyState("calendar", "No resource selected", "Pick a resource to see the summary."));
            return;
        }
        Label name = new Label(resource.name());
        name.getStyleClass().add("card-title");
        summary.getChildren().addAll(name, Layouts.muted(resource.fullLocation()),
                new FeatureTags(resource.features()), Layouts.divider(),
                Layouts.keyValue("Date", Formats.date(date.getValue())),
                Layouts.keyValue("Time", start.getValue() != null && end.getValue() != null
                        ? Formats.range(start.getValue(), end.getValue()) : "–"),
                Layouts.keyValue("Duration", start.getValue() != null && end.getValue() != null
                        ? Formats.duration(start.getValue(), end.getValue()) : "–"),
                Layouts.keyValue("Capacity", resource.capacityLabel()),
                Layouts.keyValue("Confirmation", new StatusBadge(resource.requiresApproval() ? "Needs approval" : "Instant",
                        resource.requiresApproval() ? BadgeKind.WARNING : BadgeKind.SUCCESS)));
        if (resource.requiresSafetyTraining()) {
            boolean trained = ctx.currentUser().hasValidTraining("Laboratory Safety");
            summary.getChildren().add(trained
                    ? new Banner("Your Laboratory Safety training is valid.", BadgeKind.SUCCESS, "shield")
                    : new Banner("Your Laboratory Safety training is missing or expired. The safety review may reject this request.",
                    BadgeKind.WARNING, "alert"));
        }
        if (start.getValue() != null && end.getValue() != null
                && (start.getValue().isBefore(resource.opensAt()) || end.getValue().isAfter(resource.closesAt()))) {
            summary.getChildren().add(new Banner("Outside operating hours (" + resource.hoursLabel() + ").",
                    BadgeKind.WARNING, "clock"));
        }
    }
}
