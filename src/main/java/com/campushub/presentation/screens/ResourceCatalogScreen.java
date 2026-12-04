package com.campushub.presentation.screens;

import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.ChipGroup;
import com.campushub.presentation.components.EmptyState;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.components.ResourceCard;
import com.campushub.presentation.components.SearchField;
import com.campushub.presentation.viewmodel.ReservationDraft;
import com.campushub.presentation.viewmodel.ResourceItem;
import com.campushub.presentation.viewmodel.ResourceType;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import com.campushub.presentation.util.ResourceFilter;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Screen 3 – Resource Catalog: browse rooms, laboratories, meeting spaces and equipment. */
public class ResourceCatalogScreen extends BaseScreen {

    private static final String ANY_FEATURE = "Any feature";
    private static final String ANY_CAPACITY = "Any capacity";

    private final ResourceFilter filter = new ResourceFilter();
    private final TilePane grid = Layouts.tiles(300);
    private final VBox results = new VBox(16);
    private final Label count = new Label();

    public ResourceCatalogScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        getChildren().add(new PageHeader("Resource Catalog",
                "Browse every reservable room, laboratory, meeting space and piece of equipment.",
                Buttons.secondary("Search by date & time", "search", () -> navigate(ScreenId.SEARCH))));

        SearchField search = new SearchField("Search by name, building or feature…");
        search.setPrefWidth(320);
        search.textProperty().addListener((obs, o, n) -> {
            filter.query(n);
            refresh();
        });

        ComboBox<String> capacity = new ComboBox<>();
        capacity.getItems().addAll(ANY_CAPACITY, "4+", "10+", "20+", "50+", "100+");
        capacity.setValue(ANY_CAPACITY);
        capacity.setOnAction(e -> {
            String v = capacity.getValue();
            filter.minCapacity(ANY_CAPACITY.equals(v) ? 0 : Integer.parseInt(v.replace("+", "")));
            refresh();
        });

        ComboBox<String> feature = new ComboBox<>();
        feature.getItems().add(ANY_FEATURE);
        store().resources().stream().flatMap(r -> r.features().stream()).distinct().sorted()
                .forEach(feature.getItems()::add);
        feature.setValue(ANY_FEATURE);
        feature.setOnAction(e -> {
            filter.feature(ANY_FEATURE.equals(feature.getValue()) ? null : feature.getValue());
            refresh();
        });

        ChipGroup<ResourceType> types = new ChipGroup<>();
        types.add("All", null);
        for (ResourceType t : ResourceType.values()) {
            types.add(t.plural(), t);
        }
        types.valueProperty().addListener((obs, o, n) -> {
            filter.type(n);
            refresh();
        });

        getChildren().add(Layouts.toolbar(search, capacity, feature));
        getChildren().add(types);
        count.getStyleClass().addAll("muted", "small");
        getChildren().add(count);
        getChildren().add(results);
        refresh();
    }

    private void refresh() {
        List<ResourceItem> matches = store().resources().stream().filter(filter::test).toList();
        grid.getChildren().clear();
        for (ResourceItem r : matches) {
            grid.getChildren().add(new ResourceCard(r, null,
                    () -> navigate(ScreenId.RESOURCE_DETAILS, r),
                    () -> navigate(ScreenId.CREATE_RESERVATION,
                            new ReservationDraft(r, LocalDate.now().plusDays(1), LocalTime.of(10, 0), LocalTime.of(11, 0)))));
        }
        count.setText(matches.size() + (matches.size() == 1 ? " resource found" : " resources found"));
        results.getChildren().setAll(matches.isEmpty()
                ? new EmptyState("search", "No resources match your filters",
                "Try a different search term or clear a filter.")
                : grid);
    }
}
