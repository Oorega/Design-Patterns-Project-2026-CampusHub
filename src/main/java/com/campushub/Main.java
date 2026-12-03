package com.campushub;

import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.SceneManager;
import com.campushub.presentation.util.AppIcons;
import com.campushub.presentation.util.Theme;
import javafx.application.Application;
import javafx.stage.Stage;

import com.campushub.database.DatabaseInitializer;

/** CampusHub entry point (GUI phase: simulated data only). Run with {@code .\mvnw.cmd javafx:run}. */
public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        DatabaseInitializer initializer = new DatabaseInitializer();
        initializer.initializeDatabase();

        Theme.loadFonts();
        AppContext ctx = new AppContext();
        stage.getIcons().addAll(AppIcons.windowIcons());
        SceneManager scenes = new SceneManager(stage, ctx);
        scenes.showLogin();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
