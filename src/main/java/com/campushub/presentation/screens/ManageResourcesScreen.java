package com.campushub.presentation.screens;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.ChipGroup;
import com.campushub.presentation.components.DataTable;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.ModalDialog;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.components.SearchField;
import com.campushub.presentation.components.StatusBadge;
import com.campushub.presentation.viewmodel.ResourceItem;
import com.campushub.presentation.viewmodel.ResourceType;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import com.campushub.presentation.util.ResourceFilter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Screen 5 – Manage Resources (administrator). */
public class ManageResourcesScreen extends BaseScreen {

    private final ObservableList<ResourceItem> rows = FXCollections.observableArrayList();
    private final ResourceFilter filter = new ResourceFilter();

    public ManageResourcesScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        getChildren().add(new PageHeader("Manage Resources",
                "Add, edit and remove the buildings, rooms, laboratories and equipment that can be reserved.",
                Buttons.primary("Add resource", "plus", () -> navigate(ScreenId.EDIT_RESOURCE))));

        SearchField search = new SearchField("Search resources…");
        search.setPrefWidth(320);
        search.textProperty().addListener((obs, o, n) -> {
            filter.query(n);
            reload();
        });
        ChipGroup<ResourceType> types = new ChipGroup<>();
        types.add("All types", null);
        for (ResourceType t : ResourceType.values()) {
            types.add(t.plural(), t);
        }
        types.valueProperty().addListener((obs, o, n) -> {
            filter.type(n);
            reload();
        });
        getChildren().addAll(Layouts.toolbar(search), types);

        DataTable<ResourceItem> table = new DataTable<>(rows, 4)
                .empty("grid", "No resources found", "Adjust the filters or add a new resource.")
                .node("Resource", r -> {
                    Label name = new Label(r.name());
                    name.getStyleClass().add("emphasis");
                    Label type = new Label(r.type().label());
                    type.getStyleClass().addAll("muted", "small");
                    return new VBox(1, name, type);
                }, 220)
                .text("Location", ResourceItem::fullLocation, 230)
                .text("Capacity", ResourceItem::capacityLabel, 90)
                .text("Hours", ResourceItem::hoursLabel, 110)
                .text("Owner", ResourceItem::owner, 150)
                .node("Status", r -> StatusBadge.of(r.status()), 120)
                .actions(r -> new Node[]{
                        Buttons.ghost("eye", "View details", () -> navigate(ScreenId.RESOURCE_DETAILS, r)),
                        Buttons.ghost("edit", "Edit resource", () -> navigate(ScreenId.EDIT_RESOURCE, r)),
                        Buttons.ghost("trash", "Delete resource", () -> delete(r))}, 130);
        getChildren().add(table);
        reload();
    }

    private void reload() {
        rows.setAll(store().resources().stream().filter(filter::test).toList());
    }

    private void delete(ResourceItem r) {
        if (ModalDialog.confirm(ctx, "Delete resource?",
                "“" + r.name() + "” will be removed from the catalog. Resources that already have reservations cannot be deleted.",
                "Delete", true)) {
            if (succeeded(store().deleteResource(r.id()))) {
                toast("“" + r.name() + "” was deleted.", BadgeKind.DANGER);
            }
            reload();
        }
    }
}
