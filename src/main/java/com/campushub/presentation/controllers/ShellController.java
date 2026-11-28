package com.campushub.presentation.controllers;

import com.campushub.presentation.components.Sidebar;
import com.campushub.presentation.components.TopBar;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.ScreenId;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

/** Main application frame: sidebar, top bar and the scrolling content area that hosts every screen. */
public class ShellController {

    private final AppContext ctx;

    @FXML private BorderPane frame;
    @FXML private ScrollPane contentScroll;
    @FXML private StackPane toastLayer;

    public ShellController(AppContext ctx) {
        this.ctx = ctx;
    }

    @FXML
    private void initialize() {
        ctx.navigation().attach(contentScroll);
        frame.setLeft(new Sidebar(ctx));
        frame.setTop(new TopBar(ctx));
        StackPane.setAlignment(ctx.toastHost(), Pos.BOTTOM_RIGHT);
        toastLayer.setPickOnBounds(false);
        toastLayer.getChildren().setAll(ctx.toastHost());
        ctx.navigation().navigate(ScreenId.DASHBOARD);
    }
}
