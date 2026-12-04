package com.campushub.presentation.screens;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.Card;
import com.campushub.presentation.components.FormField;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.ModalDialog;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.VBox;

/** Screen 20 – Settings. Display preferences apply to the current session. */
public class SettingsScreen extends BaseScreen {

    public SettingsScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        getChildren().add(new PageHeader("Settings", "Preferences for how CampusHub looks and notifies you."));

        Card about = new Card("Application information");
        about.getChildren().addAll(
                Layouts.keyValue("Application", "CampusHub – Campus Facilities & Equipment Reservation"),
                Layouts.keyValue("Version", "1.0-SNAPSHOT"),
                Layouts.keyValue("Data source", "SQLite database (campushub.db)"),
                Layouts.keyValue("Signed in as", ctx.currentUser().name() + " · " + ctx.role().label()));

        ComboBox<String> startPage = new ComboBox<>();
        startPage.getItems().addAll("Dashboard", "Resource Catalog", "My Reservations", "Calendar");
        startPage.setValue("Dashboard");
        ComboBox<String> timeFormat = new ComboBox<>();
        timeFormat.getItems().addAll("24-hour", "12-hour");
        timeFormat.setValue("24-hour");
        ComboBox<String> density = new ComboBox<>();
        density.getItems().addAll("Comfortable", "Compact");
        density.setValue("Comfortable");
        Card general = new Card("General & user preferences");
        general.getChildren().addAll(
                Layouts.equalRow(16, new FormField("Start page", startPage), new FormField("Time format", timeFormat)),
                new FormField("Table density", density));

        Card notify = new Card("Notification preferences");
        notify.getChildren().addAll(
                pref("Reservation confirmations and changes", true),
                pref("Approval decisions", true),
                pref("Waitlist: a slot became available", true),
                pref("Check-in reminders (15 minutes before)", true),
                pref("Weekly utilization summary (administrators)", false));

        Card security = new Card("Security");
        security.getChildren().addAll(Layouts.muted("Change the password you use to sign in."),
                Buttons.secondary("Change password", "lock", this::changePassword));

        var save = Buttons.primary("Save settings", "check", () -> toast("Settings saved for this session."));
        VBox left = new VBox(20, general, notify);
        VBox right = new VBox(20, about, security);
        getChildren().addAll(Layouts.mainAndSide(left, right, 400), save);
    }

    private void changePassword() {
        PasswordField current = new PasswordField();
        PasswordField next = new PasswordField();
        PasswordField confirm = new PasswordField();
        FormField fCurrent = new FormField("Current password", current);
        FormField fNext = new FormField("New password", next, "At least 8 characters.");
        FormField fConfirm = new FormField("Confirm new password", confirm);
        boolean ok = ModalDialog.form(ctx, "Change password", new VBox(12, fCurrent, fNext, fConfirm), "Change password", () -> {
            boolean valid = fCurrent.require(!current.getText().isEmpty(), "Enter your current password.");
            valid &= fNext.require(next.getText().length() >= 8, "Use at least 8 characters.");
            valid &= fConfirm.require(next.getText().equals(confirm.getText()), "The passwords do not match.");
            return valid;
        });
        if (ok) {
            var result = store().changePassword(current.getText(), next.getText());
            if (succeeded(result)) {
                toast("Password changed.", BadgeKind.SUCCESS);
            }
        }
    }

    private CheckBox pref(String label, boolean selected) {
        CheckBox box = new CheckBox(label);
        box.setSelected(selected);
        return box;
    }
}
