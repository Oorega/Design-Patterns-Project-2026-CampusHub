
package com.campushub.database.dao;

import com.campushub.database.DatabaseInitializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;

abstract class DatabaseTestBase {

    @TempDir
    Path tempDir;

    private String previousDatabase;

    @BeforeEach
    void setUpDatabase() throws SQLException {

        previousDatabase = System.getProperty("campushub.db");

        Path testDatabase = tempDir.resolve("test.db");

        System.setProperty(
                "campushub.db",
                testDatabase.toAbsolutePath().toString()
        );

        new DatabaseInitializer().initializeDatabase();
    }

    @AfterEach
    void restoreDatabaseProperty() {

        if (previousDatabase == null) {
            System.clearProperty("campushub.db");
        } else {
            System.setProperty("campushub.db", previousDatabase);
        }
    }
}
