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
import javafx.scene.layout.VBox;

/** Screen 20 – Settings. Values are not persisted in the GUI phase. */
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
                Layouts.keyValue("Version", "1.0-SNAPSHOT (GUI prototype)"),
                Layouts.keyValue("Data source", "In-memory demonstration data"),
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

        Card demo = new Card("Demonstration");
        demo.getChildren().addAll(Layouts.muted("Reset all sample data to its original state."),
                Buttons.dangerOutline("Reset demo data", "refresh", () -> {
                    if (ModalDialog.confirm(ctx, "Reset demo data?", "All sample reservations, approvals and notifications "
                            + "you changed will be restored.", "Reset", true)) {
                        store().reset();
                        toast("Demo data was reset.", BadgeKind.INFO);
                        navigate(ScreenId.DASHBOARD);
                    }
                }));

        var save = Buttons.primary("Save settings", "check", () -> toast("Settings saved (simulated)."));
        VBox left = new VBox(20, general, notify);
        VBox right = new VBox(20, about, demo);
        getChildren().addAll(Layouts.mainAndSide(left, right, 400), save);
    }

    private CheckBox pref(String label, boolean selected) {
        CheckBox box = new CheckBox(label);
        box.setSelected(selected);
        return box;
    }
}
