package com.campushub.presentation.components;

import com.campushub.presentation.viewmodel.ResourceItem;
import com.campushub.presentation.viewmodel.SlotAvailability;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

/** Card used by the Resource Catalog and the Search results. */
public class ResourceCard extends VBox {

    public ResourceCard(ResourceItem r, SlotAvailability availability, Runnable onDetails, Runnable onReserve) {
        getStyleClass().addAll("card", "card-hover");
        setSpacing(12);
        setPrefWidth(300);

        StackPane bubble = new StackPane(new Icon(r.type().icon(), 22).tint("tint-primary"));
        bubble.getStyleClass().addAll("icon-bubble", "tone-primary");

        Label name = new Label(r.name());
        name.getStyleClass().add("card-title");
        name.setWrapText(true);
        Label place = new Label(r.fullLocation());
        place.getStyleClass().addAll("muted", "small");
        place.setWrapText(true);
        VBox titles = new VBox(2, name, place);
        HBox.setHgrow(titles, Priority.ALWAYS);

        HBox top = new HBox(12, bubble, titles);
        top.setAlignment(Pos.CENTER_LEFT);

        HBox meta = new HBox(14,
                meta("users", r.capacityLabel()),
                meta("clock", r.hoursLabel()));
        meta.setAlignment(Pos.CENTER_LEFT);

        List<String> shown = r.features().size() > 3 ? r.features().subList(0, 3) : r.features();
        FeatureTags tags = new FeatureTags(shown);
        if (r.features().size() > 3) {
            tags.getChildren().add(new Label("+" + (r.features().size() - 3)) {{
                getStyleClass().add("feature-tag");
            }});
        }

        HBox badges = new HBox(8, StatusBadge.of(availability == null ? r.status() : availability));
        badges.setAlignment(Pos.CENTER_LEFT);
        if (r.requiresApproval()) {
            badges.getChildren().add(new StatusBadge("Approval needed", BadgeKind.PRIMARY));
        }

        Button details = Buttons.secondary("Details", null, onDetails);
        Button reserve = Buttons.primary("Reserve", "calendar", onReserve);
        reserve.setDisable(availability == SlotAvailability.MAINTENANCE || availability == SlotAvailability.CLOSED
                || (availability == null && r.status() == com.campushub.presentation.viewmodel.ResourceStatus.MAINTENANCE));
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        HBox actions = new HBox(8, details, reserve);

        getChildren().addAll(top, meta, tags, badges, spacer, actions);
    }

    private static HBox meta(String icon, String text) {
        Label label = new Label(text);
        label.getStyleClass().add("small");
        HBox box = new HBox(6, new Icon(icon, 14).tint("tint-muted"), label);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }
}
