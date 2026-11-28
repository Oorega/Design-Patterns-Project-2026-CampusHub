package com.campushub.presentation.navigation;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.ToastHost;
import com.campushub.presentation.demo.DemoDataStore;
import com.campushub.presentation.demo.Role;
import com.campushub.presentation.demo.UserItem;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.stage.Stage;

/**
 * Shared GUI session: the demo data, the active demo role, navigation and toast feedback.
 *
 * <p>Backend integration point: when the real Accounts module exists, {@link #currentUser()} and the role should
 * come from the authenticated session instead of the demo store.
 */
public final class AppContext {

    private final DemoDataStore store = new DemoDataStore();
    private final ObjectProperty<Role> role = new SimpleObjectProperty<>(Role.STUDENT);
    private final NavigationManager navigation = new NavigationManager(this);
    private final ToastHost toastHost = new ToastHost();

    private Stage stage;
    private SceneManager sceneManager;
    private String rememberedId = "";

    public DemoDataStore store() {
        return store;
    }

    public NavigationManager navigation() {
        return navigation;
    }

    public ToastHost toastHost() {
        return toastHost;
    }

    public ObjectProperty<Role> roleProperty() {
        return role;
    }

    public Role role() {
        return role.get();
    }

    public void setRole(Role newRole) {
        role.set(newRole);
    }

    /** Demonstration role switch: updates the role, re-checks the open screen and gives feedback. */
    public void switchRole(Role newRole) {
        if (newRole == null || newRole == role.get()) {
            return;
        }
        role.set(newRole);
        navigation.onRoleChanged();
        toast("Now viewing CampusHub as " + newRole.label() + " (" + currentUser().name() + ")", BadgeKind.INFO);
    }

    public UserItem currentUser() {
        return store.userForRole(role.get());
    }

    public Stage stage() {
        return stage;
    }

    void bind(Stage primaryStage, SceneManager manager) {
        this.stage = primaryStage;
        this.sceneManager = manager;
    }

    public String rememberedId() {
        return rememberedId;
    }

    public void setRememberedId(String id) {
        this.rememberedId = id == null ? "" : id;
    }

    public void login() {
        sceneManager.showShell();
    }

    public void logout() {
        sceneManager.showLogin();
    }

    public void toast(String message) {
        toastHost.show(message, BadgeKind.SUCCESS);
    }

    public void toast(String message, BadgeKind kind) {
        toastHost.show(message, kind);
    }
}
