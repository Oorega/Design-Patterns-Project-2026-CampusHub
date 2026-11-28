package com.campushub.presentation.screens;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Banner;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.Card;
import com.campushub.presentation.components.FormField;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.demo.ResourceItem;
import com.campushub.presentation.demo.ResourceStatus;
import com.campushub.presentation.demo.ResourceType;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

/** Screen 6 – Add / Edit Resource. Parameter: the {@link ResourceItem} to edit, or null to add a new one. */
public class EditResourceScreen extends BaseScreen {

    private static final List<String> KNOWN_FEATURES = List.of("Projector", "Whiteboard", "Power outlets", "Wi-Fi",
            "Video conferencing", "Fume hoods", "Oscilloscopes", "Microphone system", "Lecture recording", "HDMI");

    public EditResourceScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        ResourceItem existing = param instanceof ResourceItem r ? r : null;
        boolean editing = existing != null;

        getChildren().add(new PageHeader(editing ? "Edit Resource" : "Add Resource",
                editing ? "Update the details of " + existing.name() + "."
                        : "Create a new building resource, room, laboratory or piece of equipment."));

        TextField name = new TextField(editing ? existing.name() : "");
        name.setPromptText("e.g. Study Room C4");
        ComboBox<ResourceType> type = new ComboBox<>();
        type.getItems().addAll(ResourceType.values());
        type.setValue(editing ? existing.type() : ResourceType.STUDY_ROOM);
        ComboBox<String> building = new ComboBox<>();
        building.setEditable(true);
        building.getItems().addAll(store().buildings());
        building.setValue(editing ? existing.building() : null);
        building.setPromptText("Select or type a building");
        TextField location = new TextField(editing ? existing.location() : "");
        location.setPromptText("e.g. Floor 2 · Room 205");
        Spinner<Integer> capacity = new Spinner<>(1, 500, editing ? existing.capacity() : 4);
        capacity.setEditable(true);
        TextField owner = new TextField(editing ? existing.owner() : "");
        owner.setPromptText("Owning department");
        TextArea description = new TextArea(editing ? existing.description() : "");
        description.setPrefRowCount(3);
        description.setWrapText(true);
        description.setPromptText("Short description shown to users");

        FormField fName = new FormField("Resource name", name);
        FormField fType = new FormField("Resource type", type);
        FormField fBuilding = new FormField("Building", building);
        FormField fLocation = new FormField("Location in building", location);
        FormField fCapacity = new FormField("Capacity", capacity, "Seats – or units for equipment");
        FormField fOwner = new FormField("Owner / department", owner);
        FormField fDescription = new FormField("Description", description);

        Card basics = new Card("Basic information");
        basics.getChildren().addAll(
                Layouts.equalRow(16, fName, fType),
                Layouts.equalRow(16, fBuilding, fLocation),
                Layouts.equalRow(16, fCapacity, fOwner),
                fDescription);

        // features
        FlowPane featureBoxes = new FlowPane(16, 10);
        List<CheckBox> checks = new java.util.ArrayList<>();
        for (String f : KNOWN_FEATURES) {
            CheckBox cb = new CheckBox(f);
            cb.setSelected(editing && existing.features().contains(f));
            checks.add(cb);
            featureBoxes.getChildren().add(cb);
        }
        TextField otherFeatures = new TextField();
        otherFeatures.setPromptText("Other features, separated by commas");
        if (editing) {
            otherFeatures.setText(existing.features().stream().filter(f -> !KNOWN_FEATURES.contains(f))
                    .reduce((a, b) -> a + ", " + b).orElse(""));
        }
        CheckBox accessible = new CheckBox("Step-free accessible");
        accessible.setSelected(!editing || existing.accessible());
        CheckBox approval = new CheckBox("Requires approval");
        approval.setSelected(editing && existing.requiresApproval());
        CheckBox safety = new CheckBox("Requires safety training");
        safety.setSelected(editing && existing.requiresSafetyTraining());
        Card features = new Card("Features & booking rules");
        features.getChildren().addAll(featureBoxes, new FormField("Additional features", otherFeatures),
                new HBox(24, accessible, approval, safety));

        // hours
        Spinner<Integer> opens = new Spinner<>(0, 23, editing ? existing.opensAt().getHour() : 8);
        Spinner<Integer> closes = new Spinner<>(1, 24, editing ? existing.closesAt().getHour() : 20);
        opens.setEditable(true);
        closes.setEditable(true);
        FormField fOpens = new FormField("Opens (hour)", opens);
        FormField fCloses = new FormField("Closes (hour)", closes);
        Card hours = new Card("Operating hours");
        hours.getChildren().add(Layouts.equalRow(16, fOpens, fCloses));

        // maintenance
        DatePicker from = new DatePicker(editing ? existing.maintenanceFrom() : null);
        DatePicker to = new DatePicker(editing ? existing.maintenanceTo() : null);
        TextField note = new TextField(editing ? existing.maintenanceNote() : "");
        note.setPromptText("e.g. Annual equipment inspection");
        FormField fFrom = new FormField("Maintenance from", from);
        FormField fTo = new FormField("Maintenance until", to);
        Card maintenance = new Card("Maintenance period (optional)");
        maintenance.getChildren().addAll(Layouts.equalRow(16, fFrom, fTo), new FormField("Note", note));

        VBox main = new VBox(20, basics, features);
        VBox side = new VBox(20, hours, maintenance,
                new Banner("Changes are stored in memory only for this demonstration.", BadgeKind.INFO, "info"));
        getChildren().add(Layouts.mainAndSide(main, side, 360));

        var save = Buttons.primary(editing ? "Save changes" : "Create resource", "check", () -> {
            boolean ok = fName.require(!name.getText().isBlank(), "Please enter a resource name.");
            ok &= fBuilding.require(building.getValue() != null && !building.getValue().isBlank(), "Please choose a building.");
            ok &= fLocation.require(!location.getText().isBlank(), "Please enter the location.");
            ok &= fOwner.require(!owner.getText().isBlank(), "Please enter the owner.");
            ok &= fCloses.require(closes.getValue() != null && opens.getValue() != null && closes.getValue() > opens.getValue(),
                    "Closing hour must be after the opening hour.");
            ok &= fTo.require(from.getValue() == null && to.getValue() == null
                            || (from.getValue() != null && to.getValue() != null && !to.getValue().isBefore(from.getValue())),
                    "Set both maintenance dates, and end on or after the start.");
            if (!ok) {
                toast("Please fix the highlighted fields.", BadgeKind.DANGER);
                return;
            }
            List<String> featureList = new java.util.ArrayList<>();
            checks.stream().filter(CheckBox::isSelected).forEach(cb -> featureList.add(cb.getText()));
            Arrays.stream(otherFeatures.getText().split(",")).map(String::trim).filter(s -> !s.isEmpty())
                    .forEach(featureList::add);
            boolean inMaintenance = from.getValue() != null && !from.getValue().isAfter(java.time.LocalDate.now())
                    && !to.getValue().isBefore(java.time.LocalDate.now());
            ResourceItem item = new ResourceItem(editing ? existing.id() : "new", name.getText().trim(), type.getValue(),
                    building.getValue().trim(), location.getText().trim(), capacity.getValue(),
                    description.getText().trim(), List.copyOf(featureList), accessible.isSelected(),
                    LocalTime.of(opens.getValue(), 0), LocalTime.of(closes.getValue() == 24 ? 23 : closes.getValue(),
                    closes.getValue() == 24 ? 59 : 0),
                    owner.getText().trim(), approval.isSelected(), safety.isSelected(),
                    inMaintenance ? ResourceStatus.MAINTENANCE : (editing ? existing.status() == ResourceStatus.MAINTENANCE
                            ? ResourceStatus.AVAILABLE : existing.status() : ResourceStatus.AVAILABLE),
                    from.getValue(), to.getValue(), note.getText().trim());
            if (editing) {
                store().updateResource(item);
                toast("“" + item.name() + "” was updated.");
            } else {
                store().addResource(item);
                toast("“" + item.name() + "” was added to the catalog.");
            }
            navigate(ScreenId.MANAGE_RESOURCES);
        });
        var cancel = Buttons.secondary("Cancel", null, () -> navigate(ScreenId.MANAGE_RESOURCES));
        HBox actions = new HBox(10, Layouts.spacer(), cancel, save);
        getChildren().add(actions);
    }
}
