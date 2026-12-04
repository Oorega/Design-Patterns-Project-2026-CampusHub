package com.campushub.presentation.screens;

import com.campushub.presentation.components.Avatar;
import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Banner;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.Card;
import com.campushub.presentation.components.FormField;
import com.campushub.presentation.components.InfoGrid;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.ModalDialog;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.components.StatusBadge;
import com.campushub.presentation.viewmodel.TrainingRecord;
import com.campushub.presentation.viewmodel.UserItem;
import com.campushub.presentation.navigation.AppContext;
import javafx.geometry.Pos;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Screen 19 – User Profile. */
public class ProfileScreen extends BaseScreen {

    public ProfileScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        UserItem u = ctx.currentUser();
        getChildren().add(new PageHeader("My Profile", "Your account details and booking eligibility.",
                Buttons.primary("Edit profile", "edit", () -> edit(u))));

        Card identity = new Card();
        HBox who = new HBox(18, new Avatar(u.initials(), 72), new VBox(6, Layouts.emphasis(u.name()),
                Layouts.muted(u.email()), StatusBadge.of(u.role())));
        who.setAlignment(Pos.CENTER_LEFT);
        identity.getChildren().addAll(who, Layouts.divider(), new InfoGrid()
                .add("Full name", u.name())
                .add("Email", u.email())
                .add("University ID", u.universityId())
                .add("Phone", u.phone())
                .add("Role", u.role().label())
                .add("Account status", u.status().label()));

        Card eligibility = new Card("Eligibility & booking limits");
        eligibility.getChildren().addAll(
                Layouts.keyValue("Booking policy", u.role().bookingLimit()),
                Layouts.keyValue("Laboratory access", new StatusBadge(u.hasValidTraining("Laboratory Safety") ? "Eligible" : "Training required",
                        u.hasValidTraining("Laboratory Safety") ? BadgeKind.SUCCESS : BadgeKind.WARNING)),
                Layouts.keyValue("Equipment access", new StatusBadge(u.hasValidTraining("Equipment Handling") ? "Eligible" : "Training required",
                        u.hasValidTraining("Equipment Handling") ? BadgeKind.SUCCESS : BadgeKind.WARNING)));

        Card training = new Card("Training records");
        if (u.trainings().isEmpty()) {
            training.getChildren().add(Layouts.muted("No training completed yet."));
        }
        for (TrainingRecord t : u.trainings()) {
            VBox texts = new VBox(2, Layouts.emphasis(t.name()), Layouts.muted(t.detail()));
            HBox row = new HBox(12, texts, Layouts.spacer(), new StatusBadge(t.valid() ? "Valid" : "Not valid",
                    t.valid() ? BadgeKind.SUCCESS : BadgeKind.DANGER));
            row.setAlignment(Pos.CENTER_LEFT);
            training.getChildren().add(row);
        }
        if (!u.hasValidTraining("Laboratory Safety")) {
            training.getChildren().add(new Banner("Renew your Laboratory Safety training to book laboratories.",
                    BadgeKind.WARNING, "alert"));
        }
        VBox right = new VBox(20, eligibility, training);
        getChildren().add(Layouts.mainAndSide(identity, right, 400));
    }

    private void edit(UserItem u) {
        TextField name = new TextField(u.name());
        TextField email = new TextField(u.email());
        TextField phone = new TextField(u.phone());
        FormField fName = new FormField("Full name", name);
        FormField fEmail = new FormField("Email", email);
        FormField fPhone = new FormField("Phone", phone);
        boolean saved = ModalDialog.form(ctx, "Edit profile", new VBox(12, fName, fEmail, fPhone), "Save changes", () -> {
            boolean ok = fName.require(!name.getText().isBlank(), "Name is required.");
            ok &= fEmail.require(email.getText().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"), "Enter a valid email address.");
            return ok;
        });
        if (saved) {
            if (succeeded(store().updateUser(u.withProfile(name.getText().trim(), email.getText().trim(), phone.getText().trim())))) {
                toast("Profile updated.");
            }
            ctx.navigation().refresh();
        }
    }
}
