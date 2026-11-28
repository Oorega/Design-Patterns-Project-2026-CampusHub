package com.campushub.presentation.components;

import com.campushub.presentation.demo.Role;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/** Top bar: back button + breadcrumb, demo-role switcher, notification bell and the current user. */
public class TopBar extends HBox {

    private final AppContext ctx;
    private final HBox breadcrumb = new HBox(8);
    private final HBox userBox = new HBox(10);
    private final HBox bellHolder = new HBox();
    private boolean updatingRole;

    public TopBar(AppContext ctx) {
        this.ctx = ctx;
        getStyleClass().add("topbar");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(14);

        Button back = Buttons.ghost("arrow-left", "Back", () -> ctx.navigation().back());
        breadcrumb.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label demo = new Label("Demo role");
        demo.getStyleClass().addAll("muted", "small");
        ComboBox<Role> roles = new ComboBox<>();
        roles.getItems().addAll(Role.values());
        roles.setValue(ctx.role());
        roles.setPrefWidth(180);
        roles.setOnAction(e -> {
            if (!updatingRole && roles.getValue() != null) {
                ctx.switchRole(roles.getValue());
            }
        });
        ctx.roleProperty().addListener((obs, old, now) -> {
            updatingRole = true;
            roles.setValue(now);
            updatingRole = false;
            refreshUser();
        });

        userBox.setAlignment(Pos.CENTER_LEFT);
        bellHolder.setAlignment(Pos.CENTER);

        getChildren().addAll(back, breadcrumb, spacer, demo, roles, bellHolder, userBox);

        ctx.navigation().currentProperty().addListener((obs, old, now) -> refreshBreadcrumb(now));
        ctx.store().unreadCountBinding().addListener((obs, old, now) -> refreshBell());
        refreshUser();
        refreshBell();
        refreshBreadcrumb(null);
    }

    private void refreshBreadcrumb(ScreenId current) {
        breadcrumb.getChildren().clear();
        if (current == null) {
            return;
        }
        if (current.parent() != null) {
            Label parent = new Label(current.parent().title());
            parent.getStyleClass().add("breadcrumb");
            Label sep = new Label("/");
            sep.getStyleClass().add("breadcrumb");
            breadcrumb.getChildren().addAll(parent, sep);
        }
        Label now = new Label(current.title());
        now.getStyleClass().add("breadcrumb-current");
        breadcrumb.getChildren().add(now);
    }

    private void refreshBell() {
        bellHolder.getChildren().clear();
        Button bell = Buttons.ghost("bell", "Notifications", () -> ctx.navigation().navigate(ScreenId.NOTIFICATIONS));
        int unread = ctx.store().unreadCountBinding().get();
        if (unread > 0) {
            Label pill = new Label(String.valueOf(unread));
            pill.getStyleClass().add("count-pill");
            pill.setMouseTransparent(true);
            StackPane stack = new StackPane(bell, pill);
            StackPane.setAlignment(pill, Pos.TOP_RIGHT);
            bellHolder.getChildren().add(stack);
        } else {
            bellHolder.getChildren().add(bell);
        }
    }

    private void refreshUser() {
        userBox.getChildren().clear();
        var user = ctx.currentUser();
        Label name = new Label(user.name());
        name.getStyleClass().add("emphasis");
        userBox.getChildren().addAll(new Avatar(user.initials(), 36), name);
        userBox.setOnMouseClicked(e -> ctx.navigation().navigate(ScreenId.PROFILE));
        userBox.setCursor(javafx.scene.Cursor.HAND);
    }
}
