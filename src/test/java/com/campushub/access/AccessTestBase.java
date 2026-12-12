
package com.campushub.access;

import com.campushub.database.DatabaseInitializer;
import com.campushub.database.SchemaExtensions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;

abstract class AccessTestBase {

    @TempDir
    Path tempDir;

    private String previousDatabase;

    @BeforeEach
    void setUpDatabase() throws SQLException {
        previousDatabase = System.getProperty("campushub.db");

        Path testDatabase = tempDir.resolve("access-test.db");

        System.setProperty(
                "campushub.db",
                testDatabase.toAbsolutePath().toString()
        );

        new DatabaseInitializer().initializeDatabase();
        SchemaExtensions.apply();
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
