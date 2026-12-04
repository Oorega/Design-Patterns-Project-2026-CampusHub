package com.campushub.presentation.components;

import com.campushub.presentation.viewmodel.UserItem;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.NavGroup;
import com.campushub.presentation.navigation.ScreenId;
import com.campushub.presentation.util.AppIcons;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;

/** Left navigation. Entries are filtered by the signed-in user's role and highlight the current module. */
public class Sidebar extends VBox {

    private final AppContext ctx;
    private final VBox items = new VBox(2);
    private final VBox footer = new VBox(10);
    private final Map<ScreenId, Button> buttons = new EnumMap<>(ScreenId.class);

    public Sidebar(AppContext ctx) {
        this.ctx = ctx;
        getStyleClass().add("sidebar");

        javafx.scene.Node logo = AppIcons.logo(38);
        Label name = new Label("CampusHub");
        name.getStyleClass().add("brand-name");
        HBox brand = new HBox(12, logo, name);
        brand.getStyleClass().add("sidebar-brand");
        brand.setAlignment(Pos.CENTER_LEFT);

        ScrollPane scroll = new ScrollPane(items);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("nav-scroll");
        items.setPadding(new javafx.geometry.Insets(0, 12, 8, 12));
        VBox.setVgrow(scroll, Priority.ALWAYS);

        footer.getStyleClass().add("sidebar-footer");
        getChildren().addAll(brand, scroll, footer);

        ctx.roleProperty().addListener((obs, old, now) -> rebuild());
        ctx.navigation().currentProperty().addListener((obs, old, now) -> highlight(now));
        ctx.store().unreadCountBinding().addListener((obs, old, now) -> rebuild());
        rebuild();
    }

    private void rebuild() {
        items.getChildren().clear();
        buttons.clear();
        for (NavGroup group : NavGroup.values()) {
            boolean header = false;
            for (ScreenId id : ScreenId.values()) {
                if (id.group() != group || !id.allowedFor(ctx.role())) {
                    continue;
                }
                if (!header) {
                    Label section = new Label(group.label());
                    section.getStyleClass().add("nav-section-label");
                    section.setPadding(new javafx.geometry.Insets(14, 8, 4, 8));
                    items.getChildren().add(section);
                    header = true;
                }
                items.getChildren().add(navItem(id));
            }
        }
        buildFooter();
        highlight(ctx.navigation().current());
    }

    private HBox navItem(ScreenId id) {
        Button button = new Button(id.title(), new Icon(id.icon(), 18));
        button.getStyleClass().add("nav-item");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> ctx.navigation().navigate(id));
        buttons.put(id, button);
        HBox row = new HBox(button);
        HBox.setHgrow(button, Priority.ALWAYS);
        if (id == ScreenId.NOTIFICATIONS) {
            int unread = ctx.store().unreadCountBinding().get();
            if (unread > 0) {
                Label pill = new Label(String.valueOf(unread));
                pill.getStyleClass().add("count-pill");
                pill.setMouseTransparent(true);
                StackPane stack = new StackPane(button, pill);
                StackPane.setAlignment(pill, Pos.CENTER_RIGHT);
                StackPane.setMargin(pill, new javafx.geometry.Insets(0, 12, 0, 0));
                return new HBox(stack) {{
                    HBox.setHgrow(stack, Priority.ALWAYS);
                }};
            }
        }
        return row;
    }

    private void buildFooter() {
        footer.getChildren().clear();
        UserItem user = ctx.currentUser();
        if (user == null) {
            return;
        }
        Label name = new Label(user.name());
        name.getStyleClass().add("emphasis");
        Label role = new Label(user.role().label());
        role.getStyleClass().addAll("muted", "small");
        VBox texts = new VBox(1, name, role);
        HBox.setHgrow(texts, Priority.ALWAYS);
        HBox profile = new HBox(10, new Avatar(user.initials(), 38), texts);
        profile.setAlignment(Pos.CENTER_LEFT);

        Button logout = Buttons.secondary("Log out", "log-out", this::confirmLogout);
        logout.setMaxWidth(Double.MAX_VALUE);
        Region gap = new Region();
        gap.setMinHeight(2);
        footer.getChildren().addAll(profile, logout);
    }

    /** Asks before signing out so a mis-click does not end the session. */
    private void confirmLogout() {
        if (ModalDialog.confirm(ctx, "Log out?", "You will be returned to the login screen.", "Log out", false)) {
            ctx.logout();
        }
    }

    private void highlight(ScreenId current) {
        buttons.values().forEach(b -> b.getStyleClass().remove("nav-item-active"));
        if (current == null) {
            return;
        }
        ScreenId target = current.sidebarTarget();
        Button active = target == null ? null : buttons.get(target);
        if (active != null) {
            active.getStyleClass().add("nav-item-active");
        }
    }
}
