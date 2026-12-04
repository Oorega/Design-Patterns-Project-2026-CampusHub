package com.campushub.database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * Additive schema used by the GUI: extra per-resource/reservation/user details, notifications, activity feed and
 * approval history. Runs after {@link DatabaseInitializer}; it never changes the teammates' existing tables except
 * for one migration: older databases whose {@code reservations.status} CHECK does not allow {@code CHECKED_IN}
 * (needed by the State pattern's CheckedInState) are rebuilt once, keeping all rows.
 */
public final class SchemaExtensions {

    private static final List<String> TABLES = List.of(
            """
            CREATE TABLE IF NOT EXISTS resource_ext (
                resource_id INTEGER PRIMARY KEY,
                category TEXT,
                location TEXT,
                capacity INTEGER NOT NULL DEFAULT 1,
                description TEXT,
                owner TEXT,
                requires_approval INTEGER NOT NULL DEFAULT 0,
                requires_safety INTEGER NOT NULL DEFAULT 0,
                accessible INTEGER NOT NULL DEFAULT 0,
                status TEXT NOT NULL DEFAULT 'AVAILABLE',
                opens TEXT,
                closes TEXT,
                maint_from TEXT,
                maint_to TEXT,
                maint_note TEXT,
                FOREIGN KEY (resource_id) REFERENCES resources(resource_id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS reservation_ext (
                reservation_id INTEGER PRIMARY KEY,
                attendees INTEGER NOT NULL DEFAULT 1,
                notes TEXT,
                approver_note TEXT,
                FOREIGN KEY (reservation_id) REFERENCES reservations(reservation_id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS user_ext (
                user_id INTEGER PRIMARY KEY,
                role TEXT NOT NULL,
                FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS notifications (
                notification_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                title TEXT NOT NULL,
                message TEXT NOT NULL,
                category TEXT NOT NULL,
                created_at TEXT NOT NULL,
                is_read INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS activity_log (
                activity_id INTEGER PRIMARY KEY AUTOINCREMENT,
                text TEXT NOT NULL,
                icon TEXT NOT NULL,
                tone TEXT NOT NULL,
                created_at TEXT NOT NULL
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS approval_history (
                history_id INTEGER PRIMARY KEY AUTOINCREMENT,
                approval_id INTEGER NOT NULL,
                line TEXT NOT NULL,
                created_at TEXT NOT NULL,
                FOREIGN KEY (approval_id) REFERENCES approval_requests(approval_id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS app_meta (
                meta_key TEXT PRIMARY KEY,
                meta_value TEXT
            )
            """);

    private SchemaExtensions() {
    }

    public static void apply() throws SQLException {
        try (Connection c = DatabaseConnection.getInstance().getConnection(); Statement st = c.createStatement()) {
            for (String sql : TABLES) {
                st.executeUpdate(sql);
            }
        }
        allowCheckedInStatus();
    }

    private static void allowCheckedInStatus() throws SQLException {
        try (Connection c = DatabaseConnection.getInstance().getConnection(); Statement st = c.createStatement()) {
            String ddl = null;
            try (ResultSet rs = st.executeQuery("SELECT sql FROM sqlite_master WHERE type='table' AND name='reservations'")) {
                if (rs.next()) {
                    ddl = rs.getString(1);
                }
            }
            if (ddl == null || ddl.contains("CHECKED_IN")) {
                return;
            }
            st.execute("PRAGMA foreign_keys = OFF");
            c.setAutoCommit(false);
            try {
                st.executeUpdate("""
                        CREATE TABLE reservations_new (
                            reservation_id INTEGER PRIMARY KEY AUTOINCREMENT,
                            user_id INTEGER NOT NULL,
                            start_time TEXT NOT NULL,
                            end_time TEXT NOT NULL,
                            purpose TEXT NOT NULL,
                            status TEXT NOT NULL DEFAULT 'PENDING'
                                CHECK (status IN ('PENDING','APPROVED','CHECKED_IN','REJECTED','CANCELLED','COMPLETED')),
                            FOREIGN KEY (user_id) REFERENCES users(user_id)
                        )""");
                st.executeUpdate("INSERT INTO reservations_new SELECT reservation_id, user_id, start_time, end_time, purpose, status FROM reservations");
                st.executeUpdate("DROP TABLE reservations");
                st.executeUpdate("ALTER TABLE reservations_new RENAME TO reservations");
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
                st.execute("PRAGMA foreign_keys = ON");
            }
        }
    }
}
