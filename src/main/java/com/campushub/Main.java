package com.campushub;

import com.campushub.database.DatabaseInitializer;
import com.campushub.database.SampleDataSeeder;
import com.campushub.database.SchemaExtensions;
import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.navigation.SceneManager;
import com.campushub.presentation.util.AppIcons;
import com.campushub.presentation.util.Theme;
import javafx.application.Application;
import javafx.stage.Stage;
import com.campushub.waitlist.WaitlistModule;

/** CampusHub entry point. Creates/updates the SQLite database, then shows the login screen. Run with {@code .\mvnw.cmd javafx:run}. */
public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        new DatabaseInitializer().initializeDatabase();
        SchemaExtensions.apply();
        SampleDataSeeder.seedIfEmpty();
        WaitlistModule.init();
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
