package com.campushub.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    /** Database file; override with {@code -Dcampushub.db=path} (used by tests to get an isolated database). */
    private static String dbUrl() {
        return "jdbc:sqlite:" + System.getProperty("campushub.db", "campushub.db");
    }

    private static DatabaseConnection instance;

    private DatabaseConnection() {}

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null){
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {

        Connection connection = DriverManager.getConnection(dbUrl());

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }
}
