package com.campushub.presentation.navigation;

import com.campushub.presentation.controllers.LoginController;
import com.campushub.presentation.controllers.ShellController;
import com.campushub.presentation.util.Theme;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.stage.Screen;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

/** Switches the single application window between the login screen and the main shell. */
public final class SceneManager {

    private final Stage stage;
    private final Scene scene;
    private final AppContext ctx;

    public SceneManager(Stage stage, AppContext ctx) {
        this.stage = stage;
        this.ctx = ctx;
        ctx.bind(stage, this);
        // Size the window to the screen so it never overflows small / scaled laptop displays.
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double width = Math.min(1280, screen.getWidth() * 0.92);
        double height = Math.min(720, screen.getHeight() * 0.85);
        this.scene = new Scene(new javafx.scene.layout.StackPane(), width, height);
        scene.getStylesheets().add(Theme.stylesheet());
        stage.setScene(scene);
        stage.setMinWidth(Math.min(1000, width));
        stage.setMinHeight(Math.min(560, height));
        stage.setTitle("CampusHub");
    }

    public void showLogin() {
        scene.setRoot(load("/fxml/login.fxml", new LoginController(ctx)));
    }

    public void showShell() {
        scene.setRoot(load("/fxml/shell.fxml", new ShellController(ctx)));
    }

    private Parent load(String resource, Object controller) {
        FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(resource));
        loader.setController(controller);
        try {
            return loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load " + resource, e);
        }
    }
}
