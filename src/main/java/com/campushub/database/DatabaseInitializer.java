package com.campushub.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class DatabaseInitializer {

    public void initializeDatabase() throws SQLException {

        List<String> createTableStatements = List.of(

                """
                CREATE TABLE IF NOT EXISTS users (
                    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    email TEXT NOT NULL UNIQUE,
                    university_id TEXT UNIQUE,
                    phone_number TEXT,
                    password_hash TEXT NOT NULL,
                    user_type TEXT NOT NULL
                        CHECK (user_type IN ('STUDENT', 'FACULTY', 'STAFF', 'ADMIN')),
                    account_status TEXT NOT NULL DEFAULT 'ACTIVE'
                        CHECK (account_status IN ('ACTIVE', 'SUSPENDED'))
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS buildings (
                    building_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    location TEXT,
                    ownership TEXT,
                    opening_time TEXT,
                    closing_time TEXT
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS resources (
                    resource_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    resource_type TEXT NOT NULL
                        CHECK (resource_type IN ('ROOM', 'EQUIPMENT')),
                    building_id INTEGER,
                    FOREIGN KEY (building_id)
                        REFERENCES buildings(building_id)
                        ON DELETE SET NULL
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS rooms (
                    resource_id INTEGER PRIMARY KEY,
                    room_type TEXT NOT NULL,
                    floor INTEGER,
                    capacity INTEGER,
                    description TEXT,
                    accessibility INTEGER NOT NULL DEFAULT 0
                        CHECK (accessibility IN (0, 1)),
                    FOREIGN KEY (resource_id)
                        REFERENCES resources(resource_id)
                        ON DELETE CASCADE
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS equipment (
                    resource_id INTEGER PRIMARY KEY,
                    equipment_type TEXT NOT NULL,
                    description TEXT,
                    FOREIGN KEY (resource_id)
                        REFERENCES resources(resource_id)
                        ON DELETE CASCADE
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS features (
                    feature_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    feature_name TEXT NOT NULL UNIQUE
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS resource_features (
                    resource_id INTEGER NOT NULL,
                    feature_id INTEGER NOT NULL,
                    PRIMARY KEY (resource_id, feature_id),
                    FOREIGN KEY (resource_id)
                        REFERENCES resources(resource_id)
                        ON DELETE CASCADE,
                    FOREIGN KEY (feature_id)
                        REFERENCES features(feature_id)
                        ON DELETE CASCADE
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS reservations (
                    reservation_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    start_time TEXT NOT NULL,
                    end_time TEXT NOT NULL,
                    purpose TEXT NOT NULL,
                    status TEXT NOT NULL DEFAULT 'PENDING'
                        CHECK (status IN (
                            'PENDING', 'APPROVED', 'CHECKED_IN', 'REJECTED',
                            'CANCELLED', 'COMPLETED'
                        )),
                    FOREIGN KEY (user_id)
                        REFERENCES users(user_id)
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS reservation_resources (
                    reservation_id INTEGER NOT NULL,
                    resource_id INTEGER NOT NULL,
                    PRIMARY KEY (reservation_id, resource_id),
                    FOREIGN KEY (reservation_id)
                        REFERENCES reservations(reservation_id)
                        ON DELETE CASCADE,
                    FOREIGN KEY (resource_id)
                        REFERENCES resources(resource_id)
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS approval_requests (
                    approval_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    reservation_id INTEGER NOT NULL,
                    status TEXT NOT NULL DEFAULT 'PENDING'
                        CHECK (status IN (
                            'PENDING', 'APPROVED', 'REJECTED'
                        )),
                    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (reservation_id)
                        REFERENCES reservations(reservation_id)
                        ON DELETE CASCADE
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS approval_steps (
                    step_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    approval_id INTEGER NOT NULL,
                    step_order INTEGER NOT NULL,
                    approver_id INTEGER,
                    status TEXT NOT NULL DEFAULT 'PENDING'
                        CHECK (status IN (
                            'PENDING', 'APPROVED', 'REJECTED'
                        )),
                    decision_time TEXT,
                    UNIQUE (approval_id, step_order),
                    FOREIGN KEY (approval_id)
                        REFERENCES approval_requests(approval_id)
                        ON DELETE CASCADE,
                    FOREIGN KEY (approver_id)
                        REFERENCES users(user_id)
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS waitlists (
                    waitlist_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    resource_id INTEGER NOT NULL,
                    start_time TEXT NOT NULL,
                    end_time TEXT NOT NULL,
                    joined_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    status TEXT NOT NULL DEFAULT 'WAITING'
                        CHECK (status IN (
                            'WAITING', 'NOTIFIED', 'RESERVED', 'CANCELLED'
                        )),
                    FOREIGN KEY (user_id)
                        REFERENCES users(user_id)
                        ON DELETE CASCADE,
                    FOREIGN KEY (resource_id)
                        REFERENCES resources(resource_id)
                        ON DELETE CASCADE
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS check_ins (
                    check_in_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    reservation_id INTEGER NOT NULL UNIQUE,
                    checked_in INTEGER NOT NULL DEFAULT 0
                        CHECK (checked_in IN (0, 1)),
                    check_in_time TEXT,
                    attendance_status TEXT NOT NULL DEFAULT 'PENDING'
                            CHECK (attendance_status IN ('PENDING', 'CHECKED_IN', 'NO_SHOW')),
                    FOREIGN KEY (reservation_id)
                        REFERENCES reservations(reservation_id)
                        ON DELETE CASCADE
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS maintenance_periods (
                    maintenance_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    building_id INTEGER,
                    resource_id INTEGER,
                    start_time TEXT NOT NULL,
                    end_time TEXT NOT NULL,
                    reason TEXT,
                    CHECK (
                        (building_id IS NOT NULL AND resource_id IS NULL)
                        OR
                        (building_id IS NULL AND resource_id IS NOT NULL)
                    ),
                    FOREIGN KEY (building_id)
                        REFERENCES buildings(building_id)
                        ON DELETE CASCADE,
                    FOREIGN KEY (resource_id)
                        REFERENCES resources(resource_id)
                        ON DELETE CASCADE
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS prerequisites (
                    prerequisite_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    prerequisite_name TEXT NOT NULL UNIQUE,
                    description TEXT
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS user_prerequisites (
                    user_id INTEGER NOT NULL,
                    prerequisite_id INTEGER NOT NULL,
                    completion_date TEXT,
                    expiry_date TEXT,
                    status TEXT NOT NULL DEFAULT 'COMPLETED'
                        CHECK (status IN ('COMPLETED', 'PENDING', 'EXPIRED')),
                    PRIMARY KEY (user_id, prerequisite_id),
                    FOREIGN KEY (user_id)
                        REFERENCES users(user_id)
                        ON DELETE CASCADE,
                    FOREIGN KEY (prerequisite_id)
                        REFERENCES prerequisites(prerequisite_id)
                        ON DELETE CASCADE
                )
                """,

                """
                CREATE TABLE IF NOT EXISTS resource_prerequisites (
                    resource_id INTEGER NOT NULL,
                    prerequisite_id INTEGER NOT NULL,
                    PRIMARY KEY (resource_id, prerequisite_id),
                    FOREIGN KEY (resource_id)
                        REFERENCES resources(resource_id)
                        ON DELETE CASCADE,
                    FOREIGN KEY (prerequisite_id)
                        REFERENCES prerequisites(prerequisite_id)
                        ON DELETE CASCADE
                )
                """
        );

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             Statement statement = connection.createStatement()) {

            for (String sql : createTableStatements) {
                statement.executeUpdate(sql);
            }
        }
    }
}
