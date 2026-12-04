package com.campushub.presentation.navigation;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.ToastHost;
import com.campushub.presentation.data.CampusData;
import com.campushub.presentation.data.Result;
import com.campushub.presentation.viewmodel.Role;
import com.campushub.presentation.viewmodel.UserItem;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.stage.Stage;

/**
 * Shared GUI session: the database-backed data, the signed-in user and role, navigation and toast feedback.
 * The role comes from the authenticated user; there is no way to switch roles without signing in again.
 */
public final class AppContext {

    private final CampusData store = new CampusData();
    private final ObjectProperty<Role> role = new SimpleObjectProperty<>(Role.STUDENT);
    private final NavigationManager navigation = new NavigationManager(this);
    private final ToastHost toastHost = new ToastHost();
    private Stage stage;
    private SceneManager sceneManager;
    private String rememberedId = "";

    public CampusData store() {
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

    public UserItem currentUser() {
        return store.currentUser();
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

    /** Checks the credentials in the database; on success opens the main shell. */
    public Result<UserItem> login(String idOrEmail, String password) {
        Result<UserItem> result = store.login(idOrEmail, password);
        if (result.isOk()) {
            role.set(result.value().role());
            sceneManager.showShell();
        }
        return result;
    }

    public void logout() {
        sceneManager.showLogin();
        store.logout();
    }

    public void toast(String message) {
        toastHost.show(message, BadgeKind.SUCCESS);
    }

    public void toast(String message, BadgeKind kind) {
        toastHost.show(message, kind);
    }
}
