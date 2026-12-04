package com.campushub.presentation.screens;

import com.campushub.presentation.components.Avatar;
import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.DataTable;
import com.campushub.presentation.components.FormField;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.ModalDialog;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.components.SearchField;
import com.campushub.presentation.components.StatusBadge;
import com.campushub.presentation.viewmodel.Role;
import com.campushub.presentation.viewmodel.UserItem;
import com.campushub.presentation.viewmodel.UserStatus;
import com.campushub.presentation.navigation.AppContext;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Locale;

/** Screen 18 – User Management (administrator). */
public class UsersScreen extends BaseScreen {

    private static final String ANY = "Any";

    private final ObservableList<UserItem> rows = FXCollections.observableArrayList();
    private String query = "";
    private Role roleFilter;
    private UserStatus statusFilter;

    public UsersScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        getChildren().add(new PageHeader("User Management", "Manage accounts, roles and access.",
                Buttons.primary("Add user", "plus", () -> editDialog(null))));

        SearchField search = new SearchField("Search by name, email or ID…");
        search.setPrefWidth(320);
        search.textProperty().addListener((obs, o, n) -> {
            query = n == null ? "" : n.trim().toLowerCase(Locale.ROOT);
            reload();
        });
        ComboBox<Object> roles = new ComboBox<>();
        roles.getItems().add(ANY);
        roles.getItems().addAll(java.util.List.of(Role.values()));
        roles.setValue(ANY);
        roles.setOnAction(e -> {
            roleFilter = roles.getValue() instanceof Role r ? r : null;
            reload();
        });
        ComboBox<Object> statuses = new ComboBox<>();
        statuses.getItems().add(ANY);
        statuses.getItems().addAll(java.util.List.of(UserStatus.values()));
        statuses.setValue(ANY);
        statuses.setOnAction(e -> {
            statusFilter = statuses.getValue() instanceof UserStatus s ? s : null;
            reload();
        });
        getChildren().add(Layouts.toolbar(search, new HBox(8, new Label("Role"), roles), new HBox(8, new Label("Status"), statuses)));

        DataTable<UserItem> table = new DataTable<>(rows, 4)
                .empty("users", "No users found", "Adjust the search or filters.")
                .node("User", u -> {
                    Label name = new Label(u.name());
                    name.getStyleClass().add("emphasis");
                    Label mail = new Label(u.email());
                    mail.getStyleClass().addAll("muted", "small");
                    HBox box = new HBox(10, new Avatar(u.initials(), 34), new VBox(1, name, mail));
                    box.setAlignment(Pos.CENTER_LEFT);
                    return box;
                }, 280)
                .text("University ID", UserItem::universityId, 130)
                .node("Role", u -> StatusBadge.of(u.role()), 160)
                .node("Status", u -> StatusBadge.of(u.status()), 110)
                .text("Training", u -> (int) u.trainings().stream().filter(t -> t.valid()).count() + " valid", 100)
                .actions(u -> new Node[]{
                        Buttons.ghost("edit", "Edit user", () -> editDialog(u)),
                        Buttons.ghost(u.status() == UserStatus.ACTIVE ? "x-circle" : "check-circle",
                                u.status() == UserStatus.ACTIVE ? "Deactivate" : "Reactivate", () -> toggle(u))}, 110);
        getChildren().add(table);
        reload();
    }

    private void reload() {
        rows.setAll(store().users().stream()
                .filter(u -> query.isEmpty() || (u.name() + " " + u.email() + " " + u.universityId()).toLowerCase(Locale.ROOT).contains(query))
                .filter(u -> roleFilter == null || u.role() == roleFilter)
                .filter(u -> statusFilter == null || u.status() == statusFilter).toList());
    }

    private void toggle(UserItem u) {
        boolean deactivate = u.status() == UserStatus.ACTIVE;
        if (deactivate && u.id().equals(ctx.currentUser().id())) {
            toast("You cannot deactivate your own account.", BadgeKind.WARNING);
            return;
        }
        if (ModalDialog.confirm(ctx, deactivate ? "Deactivate user?" : "Reactivate user?",
                deactivate ? u.name() + " will no longer be able to log in or book resources."
                        : u.name() + " will regain access.", deactivate ? "Deactivate" : "Reactivate", deactivate)) {
            if (succeeded(store().updateUser(u.withStatus(deactivate ? UserStatus.INACTIVE : UserStatus.ACTIVE)))) {
                toast(u.name() + (deactivate ? " was deactivated." : " was reactivated."), deactivate ? BadgeKind.WARNING : BadgeKind.SUCCESS);
            }
            reload();
        }
    }

    private void editDialog(UserItem existing) {
        boolean editing = existing != null;
        TextField name = new TextField(editing ? existing.name() : "");
        TextField email = new TextField(editing ? existing.email() : "");
        TextField uid = new TextField(editing ? existing.universityId() : "");
        uid.setDisable(editing);
        ComboBox<Role> role = new ComboBox<>();
        role.getItems().addAll(Role.values());
        role.setValue(editing ? existing.role() : Role.STUDENT);
        FormField fName = new FormField("Full name", name);
        FormField fEmail = new FormField("Email", email);
        FormField fUid = new FormField("University ID", uid);
        FormField fRole = new FormField("Role", role, role.getValue().bookingLimit());
                VBox content = new VBox(12, fName, fEmail, fUid, fRole);
        boolean saved = ModalDialog.form(ctx, editing ? "Edit user" : "Add user", content, editing ? "Save changes" : "Add user", () -> {
            boolean ok = fName.require(!name.getText().isBlank(), "Name is required.");
            ok &= fEmail.require(email.getText().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"), "Enter a valid email address.");
            ok &= fUid.require(!uid.getText().isBlank(), "University ID is required.");
            return ok;
        });
        if (saved) {
            if (editing) {
                UserItem updated = new UserItem(existing.id(), existing.universityId(), name.getText().trim(),
                        email.getText().trim(), existing.phone(), role.getValue(), existing.status(), existing.trainings());
                if (succeeded(store().updateUser(updated))) {
                    toast("User updated.");
                }
            } else {
                if (succeeded(store().addUser(name.getText().trim(), email.getText().trim(), uid.getText().trim(), role.getValue()))) {
                    toast("User added. Initial password: " + com.campushub.presentation.data.CampusRepository.DEFAULT_PASSWORD);
                }
            }
            reload();
        }
    }
}
