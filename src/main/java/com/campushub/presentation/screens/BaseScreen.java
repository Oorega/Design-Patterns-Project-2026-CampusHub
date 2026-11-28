package com.campushub.presentation.screens;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.demo.DemoDataStore;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import javafx.scene.layout.VBox;

/**
 * Base class of every content screen. A fresh instance is created each time the screen is opened, so it always
 * reflects the current demo data. {@link #build(Object)} receives the optional navigation parameter
 * (for example the resource to display).
 */
public abstract class BaseScreen extends VBox {

    protected final AppContext ctx;

    protected BaseScreen(AppContext ctx) {
        this.ctx = ctx;
        getStyleClass().add("screen");
    }

    /** Creates the screen content. {@code param} may be null. */
    public abstract void build(Object param);

    protected DemoDataStore store() {
        return ctx.store();
    }

    protected void navigate(ScreenId id) {
        ctx.navigation().navigate(id);
    }

    protected void navigate(ScreenId id, Object param) {
        ctx.navigation().navigate(id, param);
    }

    protected void toast(String message) {
        ctx.toast(message);
    }

    protected void toast(String message, BadgeKind kind) {
        ctx.toast(message, kind);
    }
}
